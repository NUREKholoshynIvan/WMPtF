import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../api';
import { useAuth } from '../context/AuthContext';
import './Form.css';

const GENRES = ['Pop','Rock','Hip-Hop','Electronic','Jazz','Classical','R&B','Indie','Metal','Folk'];

export default function Upload() {
  const [form, setForm] = useState({ title:'', artist:'', album:'', genre:'Pop' });
  const [file, setFile] = useState(null);
  const [loading, setLoading] = useState(false);
  const { user } = useAuth();
  const nav = useNavigate();

  useEffect(() => { if (!user) nav('/login'); }, [user]);

  async function handleSubmit() {
    if (!file || !form.title || !form.artist) return alert('Заповніть поля та оберіть файл');
    setLoading(true);
    try {
      const fd = new FormData();
      fd.append('file', file);
      Object.entries(form).forEach(([k,v]) => fd.append(k,v));
      await api.post('/tracks', fd, { headers: { 'Content-Type': 'multipart/form-data' } });
      nav('/');
    } catch(e) { alert(e.response?.data?.error || 'Помилка'); }
    finally { setLoading(false); }
  }

  return (
    <div className="form-page">
      <h1>Завантажити трек</h1>
      <div className="form-card">
        <label className="form-label">Назва *</label>
        <input className="form-input" value={form.title} onChange={e => setForm({...form, title:e.target.value})} placeholder="Назва треку" />

        <label className="form-label">Виконавець *</label>
        <input className="form-input" value={form.artist} onChange={e => setForm({...form, artist:e.target.value})} placeholder="Виконавець" />

        <label className="form-label">Альбом</label>
        <input className="form-input" value={form.album} onChange={e => setForm({...form, album:e.target.value})} placeholder="Альбом (необовʼязково)" />

        <label className="form-label">Жанр</label>
        <select className="form-input" value={form.genre} onChange={e => setForm({...form, genre:e.target.value})}>
          {GENRES.map(g => <option key={g}>{g}</option>)}
        </select>

        <label className="form-label">Аудіофайл (MP3) *</label>
        <input className="form-input" type="file" accept="audio/*" onChange={e => setFile(e.target.files[0])} />

        <button className="btn btn-primary form-submit" onClick={handleSubmit} disabled={loading}>
          {loading ? 'Завантаження...' : 'Завантажити'}
        </button>
      </div>
    </div>
  );
}
