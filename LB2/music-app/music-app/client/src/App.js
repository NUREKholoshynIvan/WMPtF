import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { PlayerProvider } from './context/PlayerContext';
import Navbar from './components/Navbar';
import PlayerBar from './components/PlayerBar';
import Home from './pages/Home';
import { Login, Register } from './pages/Auth';
import Upload from './pages/Upload';
import Profile from './pages/Profile';
import Playlists from './pages/Playlists';

export default function App() {
  return (
    <AuthProvider>
      <PlayerProvider>
        <BrowserRouter>
          <Navbar />
          <Routes>
            <Route path="/"          element={<Home />} />
            <Route path="/login"     element={<Login />} />
            <Route path="/register"  element={<Register />} />
            <Route path="/upload"    element={<Upload />} />
            <Route path="/profile"   element={<Profile />} />
            <Route path="/playlists" element={<Playlists />} />
          </Routes>
          <PlayerBar />
        </BrowserRouter>
      </PlayerProvider>
    </AuthProvider>
  );
}
