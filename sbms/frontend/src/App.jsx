import { useEffect, useState } from "react";
import { NavLink, Route, Routes, useNavigate } from "react-router-dom";
import {
  Activity, BriefcaseBusiness, ChartNoAxesCombined, ChevronRight, CircleDollarSign,
  ClipboardList, LayoutDashboard, LogOut, Plus, Search, Settings2, Users, X
} from "lucide-react";
import { api, initializeCsrf } from "./api";

const money = (value) => value ?? "₱0.00";

function Login({ onLogin }) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault(); setError(""); setBusy(true);
    try { await onLogin(username, password); }
    catch (err) { setError(err.message); }
    finally { setBusy(false); }
  }

  return <main className="login-screen">
    <section className="login-card">
      <div className="brand-mark"><BriefcaseBusiness size={25} /></div>
      <p className="eyebrow">SERVICE BUSINESS MANAGEMENT</p>
      <h1>Welcome back</h1>
      <p className="muted">Sign in to manage your business workspace.</p>
      <form onSubmit={submit} className="stack-form">
        <label>Username<input autoComplete="username" value={username} onChange={e => setUsername(e.target.value)} required /></label>
        <label>Password<input type="password" autoComplete="current-password" value={password} onChange={e => setPassword(e.target.value)} required /></label>
        {error && <div className="alert">{error}</div>}
        <button className="primary full" disabled={busy}>{busy ? "Signing in..." : "Sign in"} <ChevronRight size={17} /></button>
      </form>
      <p className="login-foot">Administrator access · Secure session</p>
    </section>
  </main>;
}

function Dashboard() {
  const [stats, setStats] = useState(null);
  const [hidden, setHidden] = useState(false);
  const [error, setError] = useState("");
  useEffect(() => { api.dashboard().then(setStats).catch(e => setError(e.message)); }, []);
  const cards = [
    { label: "Total customers", value: stats?.totalCustomers ?? "—", icon: Users, tone: "blue" },
    { label: "Total job orders", value: stats?.totalJobOrders ?? "—", icon: ClipboardList, tone: "violet" },
    { label: "Today's sales", value: stats?.todaySales ?? "—", icon: CircleDollarSign, tone: "green" },
    { label: "Monthly sales", value: stats?.monthlySales ?? "—", icon: ChartNoAxesCombined, tone: "amber" }
  ];
  return <div className="page">
    <div className="page-heading"><div><p className="eyebrow">OVERVIEW</p><h1>Dashboard</h1><p className="muted">Here’s what’s happening with your business.</p></div></div>
    {error && <div className="alert">{error}</div>}
    <div className="stats-grid">{cards.map(({label,value,icon:Icon,tone}) => <article className="stat-card" key={label}><div className={"stat-icon "+tone}><Icon size={20}/></div><p>{label}</p><strong>{value}</strong></article>)}</div>
    <section className="revenue-card"><div><p className="eyebrow">BUSINESS PERFORMANCE</p><h2>Total sales</h2><p className="muted">All recorded job orders</p></div><div className="revenue-value"><strong>{hidden ? "••••••••" : money(stats?.totalSales)}</strong><button className="icon-button" onClick={() => setHidden(!hidden)} aria-label="Toggle total sales visibility"><Activity size={18}/></button></div></section>
    <div className="welcome-note"><div className="note-icon"><Settings2 size={19}/></div><div><strong>Your workspace is ready</strong><p>Use the navigation to manage customers and track service job orders.</p></div></div>
  </div>;
}

function Customers() {
  const blank = { name:"", contactNumber:"", address:"", notes:"" };
  const [items,setItems] = useState([]), [search,setSearch] = useState(""), [form,setForm] = useState(blank);
  const [editing,setEditing] = useState(null), [showForm,setShowForm] = useState(false), [error,setError] = useState("");
  async function load(term=search) { try { setItems(await api.customers(term)); setError(""); } catch(e) { setError(e.message); } }
  useEffect(() => { load(""); }, []);
  function start(item=null) { setEditing(item?.id ?? null); setForm(item ? {...item} : blank); setShowForm(true); }
  async function save(e) { e.preventDefault(); try { await api.saveCustomer(form,editing); setShowForm(false); await load(); } catch(e) { setError(e.message); } }
  async function remove(id) { if (!confirm("Delete this customer?")) return; try { await api.deleteCustomer(id); await load(); } catch(e) { setError(e.message); } }
  return <div className="page">
    <div className="page-heading"><div><p className="eyebrow">RELATIONSHIPS</p><h1>Customers</h1><p className="muted">Keep customer details organized in one place.</p></div><button className="primary" onClick={() => start()}><Plus size={17}/> Add customer</button></div>
    <div className="toolbar"><div className="search-box"><Search size={17}/><input placeholder="Search customers..." value={search} onChange={e=>setSearch(e.target.value)} onKeyDown={e=>e.key==="Enter"&&load(search)}/></div><button className="secondary" onClick={()=>load(search)}>Search</button></div>
    {error && <div className="alert">{error}</div>}
    {showForm && <div className="modal-backdrop"><form className="modal stack-form" onSubmit={save}><div className="modal-heading"><div><p className="eyebrow">CUSTOMER DETAILS</p><h2>{editing ? "Edit customer" : "New customer"}</h2></div><button type="button" className="icon-button" onClick={()=>setShowForm(false)}><X/></button></div>
      <label>Full name<input value={form.name} onChange={e=>setForm({...form,name:e.target.value})} required maxLength="255"/></label>
      <label>Contact number<input value={form.contactNumber} onChange={e=>setForm({...form,contactNumber:e.target.value})} required maxLength="100"/></label>
      <label>Address<input value={form.address||""} onChange={e=>setForm({...form,address:e.target.value})}/></label>
      <label>Notes<textarea rows="3" value={form.notes||""} onChange={e=>setForm({...form,notes:e.target.value})}/></label>
      <div className="form-actions"><button type="button" className="secondary" onClick={()=>setShowForm(false)}>Cancel</button><button className="primary">Save customer</button></div>
    </form></div>}
    <div className="table-card"><div className="table-top"><strong>Customer directory</strong><span>{items.length} records</span></div><div className="table-scroll"><table><thead><tr><th>Customer</th><th>Contact</th><th>Address</th><th>Notes</th><th></th></tr></thead><tbody>
      {items.map(c=><tr key={c.id}><td><strong>{c.name}</strong><small>Customer #{c.id}</small></td><td>{c.contactNumber}</td><td>{c.address||"—"}</td><td className="notes-cell">{c.notes||"—"}</td><td><div className="row-actions"><button onClick={()=>start(c)}>Edit</button><button className="danger-text" onClick={()=>remove(c.id)}>Delete</button></div></td></tr>)}
      {!items.length&&<tr><td colSpan="5" className="empty">No customers found. Add your first customer to get started.</td></tr>}
    </tbody></table></div></div>
  </div>;
}

function Jobs() {
  const blank = { customerId:"", serviceType:"", description:"", status:"PENDING", amount:"", paymentStatus:"UNPAID", date:new Date().toISOString().slice(0,10) };
  const [items,setItems]=useState([]),[customers,setCustomers]=useState([]),[form,setForm]=useState(blank),[editing,setEditing]=useState(null),[showForm,setShowForm]=useState(false),[error,setError]=useState("");
  async function load(){try{const [j,c]=await Promise.all([api.jobs(),api.customers()]);setItems(j);setCustomers(c);setError("");}catch(e){setError(e.message);}}
  useEffect(()=>{load();},[]);
  function start(item=null){setEditing(item?.id??null);setForm(item?{...item,customerId:String(item.customerId),amount:String(item.amount)}:blank);setShowForm(true);}
  async function save(e){e.preventDefault();try{const payload={...form,customerId:Number(form.customerId),amount:Number(form.amount)};delete payload.customerName;await api.saveJob(payload,editing);setShowForm(false);await load();}catch(e){setError(e.message);}}
  async function remove(id){if(!confirm("Delete this job order?"))return;try{await api.deleteJob(id);await load();}catch(e){setError(e.message);}}
  return <div className="page">
    <div className="page-heading"><div><p className="eyebrow">SERVICE OPERATIONS</p><h1>Job orders</h1><p className="muted">Create, update, and track your service work.</p></div><button className="primary" onClick={()=>start()}><Plus size={17}/> New job order</button></div>
    {error&&<div className="alert">{error}</div>}
    {showForm&&<div className="modal-backdrop"><form className="modal stack-form" onSubmit={save}><div className="modal-heading"><div><p className="eyebrow">WORK DETAILS</p><h2>{editing?"Edit job order":"New job order"}</h2></div><button type="button" className="icon-button" onClick={()=>setShowForm(false)}><X/></button></div>
      <label>Customer<select value={form.customerId} onChange={e=>setForm({...form,customerId:e.target.value})} required><option value="">Select customer</option>{customers.map(c=><option key={c.id} value={c.id}>{c.name}</option>)}</select></label>
      <label>Service type<input value={form.serviceType} onChange={e=>setForm({...form,serviceType:e.target.value})} required/></label>
      <label>Description<textarea rows="2" value={form.description||""} onChange={e=>setForm({...form,description:e.target.value})}/></label>
      <div className="two-fields"><label>Amount<input type="number" min="0" step="0.01" value={form.amount} onChange={e=>setForm({...form,amount:e.target.value})} required/></label><label>Date<input type="date" value={form.date||""} onChange={e=>setForm({...form,date:e.target.value})}/></label></div>
      <div className="two-fields"><label>Status<select value={form.status} onChange={e=>setForm({...form,status:e.target.value})}><option value="PENDING">Pending</option><option value="IN_PROGRESS">In progress</option><option value="DONE">Done</option></select></label><label>Payment<select value={form.paymentStatus} onChange={e=>setForm({...form,paymentStatus:e.target.value})}><option value="UNPAID">Unpaid</option><option value="PAID">Paid</option></select></label></div>
      <div className="form-actions"><button type="button" className="secondary" onClick={()=>setShowForm(false)}>Cancel</button><button className="primary">Save job order</button></div>
    </form></div>}
    <div className="table-card"><div className="table-top"><strong>All job orders</strong><span>{items.length} records</span></div><div className="table-scroll"><table><thead><tr><th>Job / Customer</th><th>Service</th><th>Status</th><th>Amount</th><th>Payment</th><th>Date</th><th></th></tr></thead><tbody>
      {items.map(j=><tr key={j.id}><td><strong>#{j.id}</strong><small>{j.customerName}</small></td><td>{j.serviceType}</td><td><span className={"status "+j.status.toLowerCase()}>{j.status.replace("_"," ")}</span></td><td><strong>{Number(j.amount||0).toLocaleString("en-PH",{style:"currency",currency:"PHP"})}</strong></td><td><span className={"status "+j.paymentStatus.toLowerCase()}>{j.paymentStatus}</span></td><td>{j.date||"—"}</td><td><div className="row-actions"><button onClick={()=>start(j)}>Edit</button><button className="danger-text" onClick={()=>remove(j.id)}>Delete</button></div></td></tr>)}
      {!items.length&&<tr><td colSpan="7" className="empty">No job orders yet. Create your first job order.</td></tr>}
    </tbody></table></div></div>
  </div>;
}

export default function App() {
  const [user,setUser]=useState(null),[checking,setChecking]=useState(true);
  const navigate=useNavigate();
  useEffect(()=>{initializeCsrf().then(()=>api.me()).then(setUser).catch(()=>setUser(null)).finally(()=>setChecking(false));},[]);
  async function login(username,password){const current=await api.login(username,password);setUser(current);navigate("/");}
  async function logout(){try{await api.logout();}finally{setUser(null);navigate("/");}}
  if(checking)return <div className="loading">Loading your workspace...</div>;
  if(!user)return <Login onLogin={login}/>;
  return <div className="app-shell">
    <aside className="sidebar"><div className="sidebar-brand"><div className="brand-mark"><BriefcaseBusiness size={21}/></div><div><strong>SBMS</strong><small>Business workspace</small></div></div>
      <p className="nav-label">WORKSPACE</p><nav>
        <NavLink to="/" end className={({isActive})=>isActive?"nav-link active":"nav-link"}><LayoutDashboard size={18}/>Dashboard</NavLink>
        <NavLink to="/customers" className={({isActive})=>isActive?"nav-link active":"nav-link"}><Users size={18}/>Customers</NavLink>
        <NavLink to="/jobs" className={({isActive})=>isActive?"nav-link active":"nav-link"}><ClipboardList size={18}/>Job orders</NavLink>
      </nav>
      <div className="sidebar-bottom"><div className="user-chip"><div className="avatar">{user.username.slice(0,1).toUpperCase()}</div><div><strong>{user.username}</strong><small>Administrator</small></div></div><button className="logout-button" onClick={logout}><LogOut size={17}/>Sign out</button></div>
    </aside>
    <main className="main-area"><header className="topbar"><span>Service Business Management</span><div className="topbar-user"><span className="online-dot"></span> Signed in as <strong>{user.username}</strong></div></header>
      <Routes><Route path="/" element={<Dashboard/>}/><Route path="/customers" element={<Customers/>}/><Route path="/jobs" element={<Jobs/>}/><Route path="*" element={<Dashboard/>}/></Routes>
    </main>
  </div>;
}
