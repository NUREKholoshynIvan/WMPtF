import { useState, useEffect } from 'react';
import api from '../api';
import { usePlayer } from '../context/PlayerContext';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';
import TrackCard from '../components/TrackCard';
import './Form.css';

export default function Playlists() {
  const [playlists, setPlaylists] = useState([]);
  const [tracks, setTracks]       = useState({});
  const [allTracks, setAllTracks] = useState([]);
  const [newName, setNewName]     = useState('');
  const [open, setOpen]           = useState(null);
  const { setQueue, play }        = usePlayer();
  const { user }                  = useAuth();
  const nav                       = useNavigate();

  useEffect(() => { if (!user) nav('/login'); }, [user]);

  useEffect(() => {
    api.get('/playlists').then(r => setPlaylists(r.data));
    api.get('/tracks').then(r => setAllTracks(r.data));
  }, []);

  async function loadTracks(pl) {
    if (open?.id === pl.id) { setOpen(null); return; }
    setOpen(pl);
    const t = allTracks.filter(t => pl.tracks.includes(t.id));
    setTracks(prev => ({...prev, [pl.id]: t}));
  }

  async function createPlaylist() {
    if (!newName.trim()) return;
    const r = await api.post('/playlists', { name: newName });
    setPlaylists(p => [...p, r.data]);
    setNewName('');
  }

  async function deletePlaylist(id) {
    await api.delete(`/playlists/${id}`);
    setPlaylists(p => p.filter(x => x.id !== id));
    if (open?.id === id) setOpen(null);
  }

  async function removeTrack(playlistId, trackId) {
    await api.delete(`/playlists/${playlistId}/tracks/${trackId}`);
    setTracks(prev => ({...prev, [playlistId]: prev[playlistId].filter(t => t.id !== trackId)}));
    setPlaylists(prev => prev.map(p => p.id === playlistId ? {...p, tracks: p.tracks.filter(t => t !== trackId)} : p));
  }

  function playAll(pl) {
    const t = tracks[pl.id] || [];
    if (t.length) { setQueue(t); play(t[0]); }
  }

  return (
    <div style={{padding:'20px',maxWidth:'720px',margin:'0 auto'}}>
      <h1 style={{color:'#fff',marginBottom:'20px'}}>Мої плейлисти</h1>

      <div style={{display:'flex',gap:'8px',marginBottom:'20px'}}>
        <input className="form-input" style={{flex:1}} placeholder="Назва нового плейлиста" value={newName}
          onChange={e => setNewName(e.target.value)} onKeyDown={e => e.key==='Enter' && createPlaylist()} />
        <button className="btn btn-primary" onClick={createPlaylist}>+ Створити</button>
      </div>

      {playlists.length === 0 && <p style={{color:'#555',textAlign:'center',padding:'40px 0'}}>Плейлистів ще немає</p>}

      <div style={{display:'flex',flexDirection:'column',gap:'10px'}}>
        {playlists.map(pl => (
          <div key={pl.id} style={{background:'#16213e',border:'1px solid #0f3460',borderRadius:'10px',overflow:'hidden'}}>
            <div style={{display:'flex',alignItems:'center',gap:'10px',padding:'12px 16px',cursor:'pointer'}} onClick={() => loadTracks(pl)}>
              <div style={{width:40,height:40,borderRadius:8,background:'#e94560',display:'flex',alignItems:'center',justifyContent:'center',fontSize:18,flexShrink:0}}>🎵</div>
              <div style={{flex:1}}>
                <p style={{color:'#fff',fontWeight:600}}>{pl.name}</p>
                <p style={{color:'#888',fontSize:'12px'}}>{pl.tracks.length} треків</p>
              </div>
              <button className="btn btn-sm btn-primary" onClick={e => {e.stopPropagation(); playAll(pl);}}>▶ Відтворити</button>
              <button className="btn btn-sm btn-danger" onClick={e => {e.stopPropagation(); deletePlaylist(pl.id);}}>✕</button>
            </div>
            {open?.id === pl.id && (
              <div style={{borderTop:'1px solid #0f3460',padding:'10px 14px',display:'flex',flexDirection:'column',gap:'6px'}}>
                {(tracks[pl.id]||[]).length === 0 && <p style={{color:'#555',fontSize:'13px'}}>Плейлист порожній</p>}
                {(tracks[pl.id]||[]).map(t => (
                  <div key={t.id} style={{display:'flex',alignItems:'center',gap:'8px'}}>
                    <div style={{flex:1}}><TrackCard track={t} onDelete={() => removeTrack(pl.id, t.id)} /></div>
                  </div>
                ))}
              </div>
            )}
          </div>
        ))}
      </div>
    </div>
  );
}
