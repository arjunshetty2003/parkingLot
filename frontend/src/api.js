export async function api(path, data) {
  const response = await fetch(
    "/api/v1/" + path,
    data && {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(data),
    },
  );
  if (response.status === 204) return;
  const result = await response.json().catch(() => null);
  if (!response.ok || !result) {
    throw new Error(
      Object.values(result?.errors || {}).join(" ") ||
        result?.message ||
        "Could not reach parking service. Check that Spring Boot is running.",
    );
  }
  return result;
}

export const time = (date) =>
  new Date(date).toLocaleTimeString("en-US", {
    hour: "numeric",
    minute: "2-digit",
  });
export const label = (value) => value[0] + value.slice(1).toLowerCase();
export const gates = (lot, type) =>
  lot?.gates.filter((g) => g.type === type && g.operational) || [];
