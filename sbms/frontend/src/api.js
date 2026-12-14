const API = "/api";

function readCookie(name) {
  return document.cookie.split("; ").find((part) => part.startsWith(name + "="))
    ?.split("=").slice(1).join("=") ?? "";
}

async function request(path, options = {}) {
  const method = (options.method || "GET").toUpperCase();
  const headers = new Headers(options.headers || {});
  if (options.body && !(options.body instanceof FormData)) headers.set("Content-Type", "application/json");
  if (!["GET", "HEAD", "OPTIONS"].includes(method)) {
    headers.set("X-XSRF-TOKEN", decodeURIComponent(readCookie("XSRF-TOKEN")));
  }
  const response = await fetch(API + path, {
    ...options, method, headers, credentials: "include"
  });
  if (response.status === 204) return null;
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.detail || data.message || "Something went wrong.");
  return data;
}

export async function initializeCsrf() {
  await fetch(API + "/auth/csrf", { credentials: "include" });
}

export const api = {
  login: async (username, password) => {
    await initializeCsrf();
    const body = new URLSearchParams({ username, password });
    const response = await fetch(API + "/auth/login", {
      method: "POST", credentials: "include",
      headers: {
        "Content-Type": "application/x-www-form-urlencoded",
        "X-XSRF-TOKEN": decodeURIComponent(readCookie("XSRF-TOKEN"))
      },
      body
    });
    if (!response.ok) {
      const error = await response.json().catch(() => ({}));
      throw new Error(error.message || "Invalid username or password.");
    }
    await initializeCsrf(); // Spring Security clears the previous CSRF token after authentication.\n    return request("/auth/me");
  },
  me: () => request("/auth/me"),
  logout: () => request("/auth/logout", { method: "POST" }),
  dashboard: () => request("/dashboard"),
  customers: (search = "") => request("/customers" + (search ? "?search=" + encodeURIComponent(search) : "")),
  saveCustomer: (customer, id) => request("/customers" + (id ? "/" + id : ""), {
    method: id ? "PUT" : "POST", body: JSON.stringify(customer)
  }),
  deleteCustomer: (id) => request("/customers/" + id, { method: "DELETE" }),
  jobs: () => request("/jobs"),
  saveJob: (job, id) => request("/jobs" + (id ? "/" + id : ""), {
    method: id ? "PUT" : "POST", body: JSON.stringify(job)
  }),
  deleteJob: (id) => request("/jobs/" + id, { method: "DELETE" })
};
