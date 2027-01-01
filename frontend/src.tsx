import { FormEvent, useEffect, useState } from "react";
import { createRoot } from "react-dom/client";
import "./style.css";

type Wallet = {id: number; label: string; balance: number};
type Transfer = {id: string; sender: number; recipient: number; credits: number; createdAt: string};
const demo = new URLSearchParams(location.search).get("demo") === "1";
const sampleWallets: Wallet[] = [
  {id: 1, label: "Everyday Wallet", balance: 3350},
  {id: 2, label: "Travel Fund", balance: 1650},
  {id: 3, label: "Savings Wallet", balance: 2000},
];
const sampleJournal: Transfer[] = [
  {id: "sample-transfer", sender: 1, recipient: 2, credits: 150, createdAt: "2026-12-31T09:30:00Z"},
];
const routes = {overview: "Overview", wallets: "Wallets", transfer: "Transfer", journal: "Journal"} as const;
type Route = keyof typeof routes;
const format = new Intl.NumberFormat("en-IN");
const getRoute = (): Route => {
  const key = location.hash.slice(2);
  return Object.hasOwn(routes, key) && (!demo || key !== "transfer") ? key as Route : "overview";
};
function encodeCredentials(user: string, password: string) {
  const bytes = new TextEncoder().encode(user + ":" + password);
  return "Basic " + btoa(Array.from(bytes, byte => String.fromCharCode(byte)).join(""));
}
async function api<T>(path: string, auth: string, init?: RequestInit): Promise<T> {
  const response = await fetch("/api/" + path, {
    ...init, headers: {Authorization: auth, ...init?.headers},
  });
  if (!response.ok) {
    const body = await response.json().catch(() => null);
    throw new Error(body?.detail ?? (response.status === 401 ? "Check the simulator credentials." : "Request failed (" + response.status + ")."));
  }
  return response.json();
}
function App() {
  const [route, setRoute] = useState(getRoute);
  const [auth, setAuth] = useState("");
  const [wallets, setWallets] = useState<Wallet[]>(demo ? sampleWallets : []);
  const [journal, setJournal] = useState<Transfer[]>(demo ? sampleJournal : []);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);
  const [walletFilter, setWalletFilter] = useState("");
  const [request, setRequest] = useState<{id: string; fingerprint: string}>();
  useEffect(() => {
    function change() { setRoute(getRoute()); }
    window.addEventListener("hashchange", change);
    return () => window.removeEventListener("hashchange", change);
  }, []);
  async function refresh(credentials: string) {
    const [nextWallets, nextJournal] = await Promise.all([
      api<Wallet[]>("wallets", credentials), api<Transfer[]>("transfers", credentials),
    ]);
    setWallets(nextWallets);
    setJournal(nextJournal);
  }
  async function login(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    const credentials = encodeCredentials(String(data.get("user")), String(data.get("password")));
    setBusy(true);
    setError("");
    try {
      await refresh(credentials);
      setAuth(credentials);
    } catch (cause) { setError(String(cause instanceof Error ? cause.message : cause)); }
    finally { setBusy(false); }
  }
  async function transfer(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const data = new FormData(event.currentTarget);
    const sender = Number(data.get("sender"));
    const recipient = Number(data.get("recipient"));
    const credits = Number(data.get("credits"));
    setError("");
    setNotice("");
    if (sender === recipient) { setError("Choose two different wallets."); return; }
    const fingerprint = JSON.stringify({sender, recipient, credits});
    const id = request?.fingerprint === fingerprint ? request.id : crypto.randomUUID();
    setRequest({id, fingerprint});
    setBusy(true);
    try {
      await api<Transfer>("transfers", auth, {
        method: "POST",
        headers: {"Content-Type": "application/json"},
        body: JSON.stringify({requestId: id, sender, recipient, credits}),
      });
      setNotice("Transfer posted. Refreshing wallet balances.");
      await refresh(auth);
      setRequest(undefined);
      setNotice("Transfer posted. Balances and journal are current.");
      location.hash = "/journal";
    } catch (cause) { setError(String(cause instanceof Error ? cause.message : cause)); }
    finally { setBusy(false); }
  }
  const label = (id: number) => wallets.find(wallet => wallet.id === id)?.label ?? String(id);
  const visible = journal.filter(entry => !walletFilter || entry.sender === Number(walletFilter) || entry.recipient === Number(walletFilter));
  return <>
    <header><a href="#/overview" className="mark">PaySphere</a><span>{demo ? "Public demo · Sample credits" : "Wallet simulator"}</span>
      {demo && <a href="./">Workspace sign-in</a>}
      {auth && <button onClick={() => {setAuth(""); setJournal([]); setWallets([]); setRequest(undefined); setError(""); setNotice(""); setWalletFilter("");}} disabled={busy}>Sign out</button>}
    </header>
    <main>
      {!demo && !auth ? <section className="login"><p className="eyebrow">Sandbox access</p><h1>Sign in to the simulator</h1>
        <p>Use your PaySphere demo credentials. The ledger holds simulated credits.</p>
        <form onSubmit={login}><label>Username<input name="user" autoComplete="username" required /></label>
          <label>Password<input name="password" type="password" autoComplete="current-password" required /></label>
          <button className="primary" disabled={busy}>{busy ? "Signing in…" : "Open workspace"}</button></form>
        <p><a href="?demo=1">Explore the public demo</a></p>
      </section> : <>
        <nav aria-label="Workspace">{Object.entries(routes).filter(([key]) => !demo || key !== "transfer").map(([key, title]) =>
          <a key={key} href={"#/" + key} aria-current={key === route ? "page" : undefined}>{title}</a>)}</nav>
        <h1>{routes[route]}</h1>
        {route === "overview" && <section className="hero"><div><p>Credits across all wallets</p>
          <strong>{format.format(wallets.reduce((sum, wallet) => sum + wallet.balance, 0))}</strong></div>
          <div><p>{wallets.length} wallets</p>{!demo && <a href="#/transfer">Create a transfer →</a>}</div></section>}
        {route === "wallets" && <section className="wallets">{wallets.map(wallet => <article key={wallet.id}>
          <h2>{wallet.label}</h2><p>{format.format(wallet.balance)} credits</p></article>)}</section>}
        {route === "transfer" && <form className="panel" onSubmit={transfer}>
          <label>From wallet<select name="sender" required defaultValue=""><option value="" disabled>Select wallet</option>
            {wallets.map(wallet => <option key={wallet.id} value={wallet.id}>{wallet.label}</option>)}</select></label>
          <label>To wallet<select name="recipient" required defaultValue=""><option value="" disabled>Select wallet</option>
            {wallets.map(wallet => <option key={wallet.id} value={wallet.id}>{wallet.label}</option>)}</select></label>
          <label>Credits<input name="credits" type="number" min="1" max="1000000000" step="1" required /></label>
          <button className="primary" disabled={busy}>{busy ? "Posting…" : "Post transfer"}</button>
        </form>}
        {route === "journal" && <section className="panel"><label>Filter by wallet<select value={walletFilter} onChange={event => setWalletFilter(event.target.value)}>
          <option value="">All wallets</option>{wallets.map(wallet => <option key={wallet.id} value={wallet.id}>{wallet.label}</option>)}
          </select></label>
          {visible.length === 0 ? <p>No matching transfers yet.</p> : <div className="table"><table>
            <caption>Up to 100 recent transfers</caption><thead><tr><th>Posted</th><th>From</th><th>To</th><th>Credits</th></tr></thead>
            <tbody>{visible.map(entry => <tr key={entry.id}><td>{new Date(entry.createdAt).toLocaleString()}</td>
              <td>{label(entry.sender)}</td><td>{label(entry.recipient)}</td><td>{format.format(entry.credits)}</td></tr>)}</tbody>
          </table></div>}
        </section>}
      </>}
      {notice && <p role="status">{notice}</p>}
      {error && <p role="alert">{error}</p>}
    </main>
  </>;
}
createRoot(document.getElementById("root")!).render(<App />);
