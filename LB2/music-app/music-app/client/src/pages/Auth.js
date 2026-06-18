import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import api from '../api';
import { useAuth } from '../context/AuthContext';
import './Form.css';

export function Login() {
  const [form, setForm] = useState({ email:'', password:'' });
  const { login } = useAuth();
  const nav = useNavigate();

  async function handleSubmit() {
    try {
      const r = await api.post('/users/login', form);
      login(r.data.token, r.data.user);
      nav('/');
    } catch(e) { alert(e.response?.data?.error || 'Помилка'); }
  }

  return (
    <div className="form-page">
      <h1>Вхід</h1>
      <div className="form-card">
        <label className="form-label">Email</label>
        <input className="form-input" type="email" value={form.email} onChange={e => setForm({...form, email:e.target.value})} />
        <label className="form-label">Пароль</label>
        <input className="form-input" type="password" value={form.password} onChange={e => setForm({...form, password:e.target.value})}
          onKeyDown={e => e.key==='Enter' && handleSubmit()} />
        <button className="btn btn-primary form-submit" onClick={handleSubmit}>Увійти</button>
        <p style={{textAlign:'center',marginTop:'12px',fontSize:'13px',color:'#888'}}>
          Немає акаунту? <Link to="/register" style={{color:'#e94560'}}>Реєстрація</Link>
        </p>
      </div>
    </div>
  );
}

export function Register() {
  const [form, setForm] = useState({ username:'', email:'', password:'' });
  const { login } = useAuth();
  const nav = useNavigate();

  async function handleSubmit() {
    try {
      const r = await api.post('/users/register', form);
      login(r.data.token, r.data.user);
      nav('/');
    } catch(e) { alert(e.response?.data?.error || 'Помилка'); }
  }

  return (
    <div className="form-page">
      <h1>Реєстрація</h1>
      <div className="form-card">
        <label className="form-label">Імʼя користувача</label>
        <input className="form-input" value={form.username} onChange={e => setForm({...form, username:e.target.value})} />
        <label className="form-label">Email</label>
        <input className="form-input" type="email" value={form.email} onChange={e => setForm({...form, email:e.target.value})} />
        <label className="form-label">Пароль</label>
        <input className="form-input" type="password" value={form.password} onChange={e => setForm({...form, password:e.target.value})} />
        <button className="btn btn-primary form-submit" onClick={handleSubmit}>Зареєструватись</button>
        <p style={{textAlign:'center',marginTop:'12px',fontSize:'13px',color:'#888'}}>
          Вже є акаунт? <Link to="/login" style={{color:'#e94560'}}>Увійти</Link>
        </p>
      </div>
    </div>
  );
}
