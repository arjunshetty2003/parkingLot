import React, { useEffect, useState, useRef } from "react";
import { Building2, Ticket, LogOut, X, Plus, CheckCircle2 } from "lucide-react";
import { api, gates, label } from "./api";

export function Facility({ lot, refresh, choose }) {
  const [kind, setKind] = useState(lot ? "Floor" : "Lot");
  const [busy, setBusy] = useState(false),
    [message, notify] = useState(""),
    [error, report] = useState("");
  async function save(e) {
    e.preventDefault();
    const form = e.target;
    const values = Object.fromEntries(new FormData(form));
    const paths = {
      Lot: "lots",
      Floor: "lots/" + lot?.id + "/floors",
      Gate: "lots/" + lot?.id + "/gates",
      Spot: "floors/" + values.floor + "/spots",
    };
    delete values.floor;
    for (const key in values) values[key] = values[key].trim();
    if (Object.values(values).includes(""))
      return report("Please fill in every field.");
    if (kind === "Floor") values.floorNumber = Number(values.floorNumber);
    setBusy(true);
    report("");
    notify("");
    try {
      const { id } = await api("admin/" + paths[kind], values);
      notify(kind + " #" + id + " created.");
      if (kind === "Lot") choose(id);
      form.reset();
      refresh();
    } catch (e) {
      report(e.message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <div className="dashboard">
      <form className="card stack" onSubmit={save}>
        <h2>
          <Plus />
          Add to facility
        </h2>
        <div className="row choices">
          {["Lot", "Floor", "Gate", "Spot"].map((k) => (
            <button
              key={k}
              type="button"
              disabled={
                busy ||
                (k !== "Lot" && !lot) ||
                (k === "Spot" && !lot?.floors.length)
              }
              className={kind === k ? "primary" : ""}
              onClick={() => {
                setKind(k);
                notify("");
                report("");
              }}
            >
              {k}
            </button>
          ))}
        </div>
        {kind === "Lot" && (
          <>
            <label>
              Lot name
              <input required name="name" />
            </label>
            <label>
              Address
              <input required name="address" />
            </label>
          </>
        )}
        {kind === "Floor" && (
          <label>
            Floor number
            <input required type="number" name="floorNumber" min="0" />
          </label>
        )}
        {kind === "Gate" && (
          <>
            <label>
              Gate number
              <input required name="gateNumber" />
            </label>
            <label>
              Gate type
              <select name="gateType">
                <option>ENTRY</option>
                <option>EXIT</option>
              </select>
            </label>
          </>
        )}
        {kind === "Spot" && (
          <>
            <label>
              Floor
              <select name="floor" required>
                {lot.floors.map((f) => (
                  <option key={f.id} value={f.id}>
                    Floor {f.number}
                  </option>
                ))}
              </select>
            </label>
            <label>
              Spot number
              <input name="spotNumber" required />
            </label>
            <label>
              Spot size
              <select name="spotType">
                <option>SMALL</option>
                <option>MEDIUM</option>
                <option>LARGE</option>
              </select>
            </label>
          </>
        )}
        <button className="primary" disabled={busy}>
          Create {kind.toLowerCase()}
        </button>
        {message && <div role="status">{message}</div>}
        {error && <p role="alert">{error}</p>}
      </form>
      <section className="stack card">
        <h2>
          <Building2 />
          {lot?.name || "New facility"}
        </h2>
        <div>{lot?.address}</div>
        <div>
          Create a lot, add entry and exit gates, then add a floor and its
          parking spots.
        </div>
        {lot?.gates.map((g) => (
          <div className="between" key={g.id}>
            <b>{g.number}</b>
            {label(g.type)} gate {!g.operational && "(disabled)"}
          </div>
        ))}
        {lot?.floors.map((f) => (
          <div className="between" key={f.id}>
            <b>Floor {f.number}</b>
            {f.available} of {f.total} available
          </div>
        ))}
      </section>
    </div>
  );
}

function Countdown({ deadline, onExpire }) {
  const [now, set] = useState(Date.now());
  const remaining = Math.max(0, Math.ceil((Date.parse(deadline) - now) / 1000));
  useEffect(() => {
    const timer = setInterval(() => set(Date.now()), 1000);
    return () => clearInterval(timer);
  }, []);
  useEffect(() => {
    if (!remaining) onExpire();
  }, [remaining]);
  return (
    <b>
      {Math.floor(remaining / 60)}:{String(remaining % 60).padStart(2, "0")}
    </b>
  );
}

const amount = (value) => Number(value).toFixed(2);

export function TicketDialog({ id, lots, close, refresh }) {
  const ref = useRef();
  const [data, set] = useState(null),
    [error, report] = useState(""),
    [busy, setBusy] = useState(false);
  const [method, select] = useState("UPI");
  const [gate, setGate] = useState("");
  const pending = useRef(false);
  async function load(action) {
    if (pending.current) return;
    pending.current = true;
    setBusy(true);
    report("");
    try {
      if (action) {
        try {
          await action();
        } catch (err) {
          report(err.message);
        }
        refresh();
      }
      const path = "parking/tickets/" + id;
      const [ticket, context] = await Promise.all([
        api(path),
        api("operations/tickets/" + id),
      ]);
      const payment = context.paymentId
        ? await api("payments/" + context.paymentId)
        : null;
      const fee =
        ticket.ticketStatus === "ACTIVE" ? await api(path + "/fee") : null;
      set({ ticket, payment, fee, lotId: context.lotId });
    } catch (err) {
      report(err.message);
      set(null);
    } finally {
      pending.current = false;
      setBusy(false);
    }
  }
  useEffect(() => {
    const dialog = ref.current;
    dialog.showModal();
    load();
    return () => dialog.close();
  }, []);
  const { ticket, payment, fee, lotId } = data || {};
  const lot = lots.find((l) => l.id === lotId);
  const exits = gates(lot, "EXIT");
  const resolve = (op) =>
    load(() => api("payments/" + payment.paymentId + "/" + op, {}));
  return (
    <dialog
      ref={ref}
      aria-labelledby="ticket-title"
      onCancel={(e) => {
        e.preventDefault();
        if (!busy) close();
      }}
    >
      <div className="stack">
        <div className="between">
          <h2 id="ticket-title">
            <Ticket />
            Ticket #{id}
          </h2>
          <button
            className="icon"
            disabled={busy}
            onClick={close}
            aria-label="Close"
          >
            <X />
          </button>
        </div>
        {ticket && (
          <>
            <div className="summary">
              <div className="between">
                <strong>{ticket.registrationNumber}</strong>
                <span className={"badge " + ticket.ticketStatus}>
                  {label(ticket.ticketStatus)}
                </span>
              </div>
              <div>
                {lot?.name} · Floor {ticket.floorNumber} · Spot{" "}
                {ticket.spotNumber}
              </div>
              <div>Entered {new Date(ticket.entryTime).toLocaleString()}</div>
              {ticket.exitTime && (
                <div>Exited {new Date(ticket.exitTime).toLocaleString()}</div>
              )}
            </div>
            {fee && (
              <>
                <div className="between">
                  Total fee<b>{amount(fee.totalFee)}</b>
                </div>
                <div className="between">
                  Paid<b>{amount(fee.totalPaid)}</b>
                </div>
                <div className="between">
                  <b>Outstanding</b>
                  <strong>{amount(fee.outstandingAmount)}</strong>
                </div>
                {payment && (
                  <div>
                    Payment #{payment.paymentId} · {payment.paymentMethod} ·{" "}
                    {label(payment.paymentStatus)}
                  </div>
                )}
                {payment?.paymentStatus === "PENDING" ? (
                  <>
                    <div className="between">
                      Simulated payment · {amount(payment.amount)}
                      {payment.expiresAt && (
                        <Countdown
                          key={payment.paymentId}
                          deadline={payment.expiresAt}
                          onExpire={() => load()}
                        />
                      )}
                    </div>
                    <div className="row">
                      <button disabled={busy} onClick={() => resolve("fail")}>
                        Fail payment
                      </button>
                      <button
                        className="primary"
                        disabled={busy}
                        onClick={() => resolve("confirm")}
                      >
                        Confirm payment
                      </button>
                    </div>
                  </>
                ) : fee.outstandingAmount > 0 ? (
                  <>
                    <label>
                      Payment method
                      <select
                        value={method}
                        onChange={(e) => select(e.target.value)}
                      >
                        {["UPI", "CARD", "CASH"].map((m) => (
                          <option key={m}>{m}</option>
                        ))}
                      </select>
                    </label>
                    <button
                      className="primary"
                      disabled={busy}
                      onClick={() =>
                        load(() =>
                          api("payments", {
                            ticketId: id,
                            paymentMethod: method,
                          }),
                        )
                      }
                    >
                      Start simulated payment
                    </button>
                  </>
                ) : (
                  <>
                    <div role="status">
                      <CheckCircle2 size={18} /> Balance settled
                    </div>
                    {payment?.paymentStatus === "SUCCESS" && (
                      <div>
                        Exit grace until{" "}
                        {new Date(
                          Date.parse(payment.completedAt) + 900000,
                        ).toLocaleTimeString()}
                      </div>
                    )}
                    {exits.length ? (
                      <>
                        <label>
                          Exit gate
                          <select
                            value={gate || exits[0].id}
                            onChange={(e) => setGate(e.target.value)}
                          >
                            {exits.map((g) => (
                              <option key={g.id} value={g.id}>
                                {g.number}
                              </option>
                            ))}
                          </select>
                        </label>
                        <button
                          className="primary"
                          disabled={busy}
                          onClick={() =>
                            load(() =>
                              api("parking/exit", {
                                ticketId: id,
                                exitGateId: Number(gate || exits[0].id),
                              }),
                            )
                          }
                        >
                          <LogOut />
                          Check out
                        </button>
                      </>
                    ) : (
                      <div>
                        Add an operational exit gate in Facility to check out.
                      </div>
                    )}
                  </>
                )}
              </>
            )}
          </>
        )}
        {error && <p role="alert">{error}</p>}
        {busy ? (
          <div>Updating ticket…</div>
        ) : (
          (!ticket || fee) && (
            <button className="link" onClick={() => load()}>
              Refresh ticket
            </button>
          )
        )}
      </div>
    </dialog>
  );
}
