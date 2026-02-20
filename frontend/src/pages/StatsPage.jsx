import React, { useState, useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { urlAPI } from '../api';

const StatsPage = () => {
  const { shortCode } = useParams();
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    urlAPI.getStats(shortCode)
      .then(({ data }) => setStats(data))
      .catch(() => setStats(null))
      .finally(() => setLoading(false));
  }, [shortCode]);

  if (loading) return <div style={s.center}>Loading stats...</div>;
  if (!stats) return <div style={s.center}>URL not found. <Link to="/">Go back</Link></div>;

  return (
    <div style={s.app}>
      <nav style={s.nav}>
        <div style={s.navInner}>
          <Link to="/" style={s.back}>← Back</Link>
          <h1 style={s.logo}>⚡ LinkSnap — Stats</h1>
        </div>
      </nav>
      <div style={s.main}>
        <div style={s.card}>
          <h2 style={s.title}>📊 Analytics for /{stats.shortCode}</h2>
          <div style={s.statsGrid}>
            <div style={s.stat}>
              <span style={s.statNum}>{stats.totalClicks}</span>
              <span style={s.statLabel}>Total Clicks</span>
            </div>
            <div style={s.stat}>
              <span style={s.statNum}>{stats.expiresAt ? new Date(stats.expiresAt).toLocaleDateString() : 'Never'}</span>
              <span style={s.statLabel}>Expires</span>
            </div>
            <div style={s.stat}>
              <span style={s.statNum}>{new Date(stats.createdAt).toLocaleDateString()}</span>
              <span style={s.statLabel}>Created</span>
            </div>
          </div>
          <div style={s.urlBox}>
            <p style={s.urlLabel}>Original URL</p>
            <a href={stats.originalUrl} target="_blank" rel="noreferrer" style={s.urlLink}>{stats.originalUrl}</a>
          </div>
        </div>
      </div>
    </div>
  );
};

const s = {
  app: { minHeight: '100vh', background: '#f0f2f5', fontFamily: 'Inter, sans-serif' },
  nav: { background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', padding: '1rem 2rem', color: '#fff' },
  navInner: { maxWidth: 700, margin: '0 auto', display: 'flex', alignItems: 'center', gap: 20 },
  back: { color: '#fff', textDecoration: 'none', fontSize: 14 },
  logo: { margin: 0, fontSize: 20, fontWeight: 700 },
  main: { maxWidth: 700, margin: '2rem auto', padding: '0 2rem' },
  card: { background: '#fff', borderRadius: 12, padding: '2rem', boxShadow: '0 2px 8px rgba(0,0,0,0.08)' },
  title: { margin: '0 0 1.5rem', fontSize: 20, fontWeight: 700 },
  statsGrid: { display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 16, marginBottom: 24 },
  stat: { background: '#f9fafb', borderRadius: 10, padding: '1.2rem', textAlign: 'center', display: 'flex', flexDirection: 'column', gap: 6 },
  statNum: { fontSize: 28, fontWeight: 800, color: '#667eea' },
  statLabel: { fontSize: 12, color: '#6b7280', fontWeight: 600 },
  urlBox: { background: '#f0f4ff', borderRadius: 8, padding: '1rem' },
  urlLabel: { margin: '0 0 6px', fontSize: 12, color: '#6b7280', fontWeight: 600 },
  urlLink: { color: '#667eea', fontSize: 14, wordBreak: 'break-all' },
  center: { display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100vh', gap: 8, fontSize: 16 },
};

export default StatsPage;
