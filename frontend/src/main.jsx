import React, { useState, useEffect } from "react";
import { createRoot } from "react-dom/client";
import {
  LayoutDashboard,
  Ticket,
  Building2,
  Clock3,
  MapPin,
  ArrowRight,
  Search,
  LogIn,
  Check,
  ChevronRight,
  ChevronDown,
  RefreshCw,
  History,
  Layers,
  CarFront,
} from "lucide-react";
import { api, label, time, gates } from "./api";
import { Vehicle, Deck } from "./Artwork";
import { Facility, TicketDialog } from "./Workflows";
import "./styles.css";

function Clock() {
  const [now, set] = useState(new Date());
  useEffect(() => {
    const interval = setInterval(() => set(new Date()), 1000);
    return () => clearInterval(interval);
  }, []);
  return (
    <div className="clock">
      <Clock3 size={17} />
      {time(now)}
      <span>
        {now.toLocaleDateString("en-US", {
          weekday: "short",
          month: "short",
          day: "numeric",
        })}
      </span>
    </div>
  );
}

function Entry({ lot, open, setup, refresh }) {
  const [type, select] = useState("CAR");
  const [busy, setBusy] = useState(false);
  const [error, report] = useState("");
  const entries = gates(lot, "ENTRY");
  async function submit(e) {
    e.preventDefault();
    const data = new FormData(e.currentTarget);
    const registrationNumber = data.get("plate").trim().toUpperCase();
    if (!registrationNumber) return report("Enter a registration number.");
    setBusy(true);
    report("");
    try {
      const ticket = await api("parking/entry", {
        registrationNumber,
        vehicleType: type,
        gateId: Number(data.get("gate")),
      });
      open(ticket.ticketId);
      e.target.reset();
      refresh();
    } catch (err) {
      report(err.message);
    } finally {
      setBusy(false);
    }
  }
  return (
    <form className="card entry" onSubmit={submit}>
      <h2>
        <LogIn />
        Vehicle entry
      </h2>
      <div className="fields">
        <label>
          Registration number
          <input
            required
            name="plate"
            maxLength="20"
            placeholder="e.g. KA 01 AB 1234"
            autoComplete="off"
          />
        </label>
        <label>
          Entry gate
          <select name="gate" required disabled={!entries.length}>
            {!entries.length && <option>No entry gates</option>}
            {entries.map((g) => (
              <option key={g.id} value={g.id}>
                {g.number}
              </option>
            ))}
          </select>
        </label>
      </div>
      <fieldset>
        <legend>Vehicle type</legend>
        <div className="tiles">
          {["CAR", "BIKE", "TRUCK"].map((v) => (
            <label key={v} className={type === v ? "selected" : ""}>
              <input
                type="radio"
                name="vehicle"
                value={v}
                checked={type === v}
                onChange={() => select(v)}
              />
              {type === v && <Check className="tick" />}
              <Vehicle type={v} />
              {label(v)}
            </label>
          ))}
        </div>
      </fieldset>
      {error && <p role="alert">{error}</p>}
      {entries.length ? (
        <button className="primary" disabled={busy}>
          {busy ? "Issuing…" : "Issue ticket"}
          <ArrowRight />
        </button>
      ) : (
        <button type="button" className="primary" onClick={setup}>
          Set up facility
          <ArrowRight />
        </button>
      )}
    </form>
  );
}

function Capacity({ lot }) {
  const sum = (k) => lot?.floors.reduce((s, f) => s + f[k], 0) || 0;
  const total = sum("total"),
    available = sum("available"),
    occupied = sum("occupied");
  return (
    <section className="capacity card">
      <Deck />
      <h2>
        <Layers />
        Lot capacity
      </h2>
      <div className="count">
        {lot ? available : "—"} <small>/ {total}</small>
      </div>
      <div>Available spots</div>
      <div className="track">
        <div style={{ width: (total ? (available / total) * 100 : 0) + "%" }} />
      </div>
      <div className="between">
        <span>{occupied} occupied</span>
        <span>{total - occupied - available} out of service</span>
      </div>
    </section>
  );
}

function Lookup({ open }) {
  return (
    <form
      className="lookup card"
      onSubmit={(e) => {
        e.preventDefault();
        open(Number(e.target.elements.ticket.value));
      }}
    >
      <h2>
        <Search />
        Ticket lookup
      </h2>
      <div className="row">
        <input
          aria-label="Ticket ID"
          type="number"
          min="1"
          required
          name="ticket"
          placeholder="Enter ticket ID"
        />
        <button className="dark">
          Find ticket
          <ArrowRight />
        </button>
      </div>
    </form>
  );
}

function Tickets({ rows, open, all, view, page, change }) {
  return (
    <section className="card table">
      <div className="between heading">
        <h2>
          <History />
          {all ? "Ticket history" : "Recent tickets"}
        </h2>
        {!all && (
          <button className="link" onClick={view}>
            View all <ArrowRight />
          </button>
        )}
      </div>
      <div className="scroll">
        <table>
          <thead>
            <tr>
              {[
                "Ticket",
                "Registration",
                "Vehicle",
                "Spot",
                "Entry time",
                "Status",
                "",
              ].map((h) => (
                <th key={h}>{h}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {rows.slice(0, all ? 20 : 5).map((t) => (
              <tr key={t.ticketId} onClick={() => open(t.ticketId)}>
                <td>
                  <button className="link">#{t.ticketId}</button>
                </td>
                <td>
                  <b>{t.registrationNumber}</b>
                </td>
                <td>{label(t.vehicleType)}</td>
                <td>
                  {t.spotNumber} <span>· Floor {t.floorNumber}</span>
                </td>
                <td>
                  {new Date(t.entryTime).toLocaleDateString("en-US", {
                    month: "short",
                    day: "numeric",
                  })}
                  , {time(t.entryTime)}
                </td>
                <td>
                  <span className={"badge " + t.ticketStatus}>
                    {label(t.ticketStatus)}
                  </span>
                </td>
                <td>
                  <ChevronRight size={16} />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {!rows.length && (
        <div className="empty">
          <CarFront />
          No tickets on this page
        </div>
      )}
      {all && (
        <div className="between paging">
          <button disabled={!page} onClick={() => change(page - 1)}>
            Previous
          </button>
          Page {page + 1}
          <button disabled={rows.length < 20} onClick={() => change(page + 1)}>
            Next
          </button>
        </div>
      )}
    </section>
  );
}

function App() {
  const [tab, navigate] = useState(0),
    [lots, setLots] = useState([]),
    [id, select] = useState(null);
  const [rows, setRows] = useState([]),
    [page, setPage] = useState(0),
    [ticket, open] = useState(null);
  const [version, reload] = useState(0),
    [error, report] = useState(""),
    [busy, loading] = useState(true);
  const refresh = () => reload((v) => v + 1);
  const lot = lots.find((l) => l.id === id) || lots[0];
  function go(index) {
    navigate(index);
    setPage(0);
  }
  function choose(value) {
    select(value);
    setPage(0);
    setRows([]);
  }
  useEffect(() => {
    let live = true;
    async function load() {
      loading(true);
      try {
        const list = await api("operations/lots");
        const current = list.find((l) => l.id === id) || list[0];
        const tickets = current
          ? await api("operations/lots/" + current.id + "/tickets?page=" + page)
          : [];
        if (live) {
          setLots(list);
          setRows(tickets);
          report("");
        }
      } catch (e) {
        if (live) report(e.message);
      } finally {
        if (live) loading(false);
      }
    }
    load();
    const timer = setInterval(load, 30000);
    return () => {
      live = false;
      clearInterval(timer);
    };
  }, [version, id, page]);
  return (
    <>
      <header>
        <div className="wrap bar">
          <div className="brand">
            <i>P</i>Parklane
          </div>
          <nav>
            {[LayoutDashboard, Ticket, Building2].map((Icon, i) => (
              <button
                key={i}
                className={tab === i ? "active" : ""}
                onClick={() => go(i)}
              >
                <Icon />
                {["Operations", "Tickets", "Facility"][i]}
              </button>
            ))}
          </nav>
          <Clock />
        </div>
      </header>
      <main className="wrap">
        <div className="between title">
          <h1>{["Parking operations", "Tickets", "Facility setup"][tab]}</h1>
          <div className="row">
            <div className="location">
              <MapPin />
              <select
                aria-label="Parking lot"
                disabled={!lots.length}
                value={lot?.id || ""}
                onChange={(e) => choose(Number(e.target.value))}
              >
                {!lots.length && (
                  <option>{busy ? "Loading…" : "No lots available"}</option>
                )}
                {lots.map((l) => (
                  <option value={l.id} key={l.id}>
                    {l.name} · #{l.id}
                  </option>
                ))}
              </select>
              <ChevronDown />
            </div>
            <button
              className="icon"
              onClick={refresh}
              aria-label="Refresh"
              disabled={busy}
            >
              <RefreshCw />
            </button>
          </div>
        </div>
        {error && <p role="alert">{error}</p>}
        {tab === 0 && (
          <div className="dashboard">
            <Entry
              key={lot?.id}
              lot={lot}
              open={open}
              setup={() => go(2)}
              refresh={refresh}
            />
            <aside>
              <Capacity lot={lot} />
              <Lookup open={open} />
            </aside>
          </div>
        )}
        {tab === 1 && <Lookup open={open} />}
        {tab !== 2 ? (
          <Tickets
            rows={rows}
            all={tab === 1}
            page={page}
            change={setPage}
            open={open}
            view={() => go(1)}
          />
        ) : (
          <Facility key={lot?.id} lot={lot} refresh={refresh} choose={choose} />
        )}
      </main>
      {ticket && (
        <TicketDialog
          id={ticket}
          lots={lots}
          close={() => {
            open(null);
            refresh();
          }}
          refresh={refresh}
        />
      )}
    </>
  );
}
createRoot(document.getElementById("root")).render(<App />);
