import { useState, useEffect } from 'react';
import api from '../api';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import './Form.css';

export default function Profile() {
  const { user, login, logout } = useAuth();
  const nav = useNavigate();
  const [form, setForm] = useState({ username:'', bio:'' });
  const [saved, setSaved] = useState(false);

  useEffect(() => {
    if (!user) { nav('/login'); return; }
    api.get('/users/profile').then(r => setForm({ username: r.data.username, bio: r.data.bio || '' }));
  }, [user]);

  async function handleSave() {
    try {
      const r = await api.put('/users/profile', form);
      login(localStorage.getItem('token'), { ...user, username: r.data.username });
      setSaved(true);
      setTimeout(() => setSaved(false), 2000);
    } catch(e) { alert(e.response?.data?.error || 'Помилка'); }
  }

  function handleLogout() { logout(); nav('/login'); }

  return (
    <div className="form-page">
      <h1>Мій профіль</h1>
      <div className="form-card">
        <div style={{textAlign:'center',marginBottom:'20px'}}>
          <div style={{width:72,height:72,borderRadius:'50%',background:'#e94560',display:'flex',alignItems:'center',justifyContent:'center',fontSize:28,margin:'0 auto 10px'}}>
            {form.username?.[0]?.toUpperCase() || '?'}
          </div>
          <p style={{color:'#888',fontSize:'13px'}}>{user?.email}</p>
        </div>

        <label className="form-label">Імʼя користувача</label>
        <input className="form-input" value={form.username} onChange={e => setForm({...form, username:e.target.value})} />

        <label className="form-label">Про себе</label>
        <textarea className="form-input" rows={3} value={form.bio} onChange={e => setForm({...form, bio:e.target.value})}
          placeholder="Розкажіть про себе..." style={{resize:'vertical'}} />

        <button className="btn btn-primary form-submit" onClick={handleSave}>
          {saved ? '✓ Збережено' : 'Зберегти'}
        </button>
        <button className="btn form-submit" onClick={handleLogout} style={{marginTop:'8px',background:'#2a2a4a',color:'#ccc'}}>
          Вийти з акаунту
        </button>
      </div>
    </div>
  );
}
