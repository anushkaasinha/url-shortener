import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { urlAPI } from '../api';
import toast from 'react-hot-toast';

const HomePage = () => {
  const [urls, setUrls] = useState([]);
  const [loading, setLoading] = useState(false);
  const [form, setForm] = useState({ originalUrl: '', customCode: '', expiryDays: 30 });
  const [creating, setCreating] = useState(false);
  const [copiedCode, setCopiedCode] = useState(null);

  useEffect(() => { fetchUrls(); }, []);

  const fetchUrls = async () => {
    setLoading(true);
    try {
      const { data } = await urlAPI.getAll({ page: 0, size: 20 });
      setUrls(data.content || []);
    } catch { toast.error('Failed to load URLs'); }
    finally { setLoading(false); }
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    setCreating(true);
    try {
      const payload = { originalUrl: form.originalUrl, expiryDays: Number(form.expiryDays) };
      if (form.customCode) payload.customCode = form.customCode;
      await urlAPI.create(payload);
      toast.success('Short URL created!');
      setForm({ originalUrl: '', customCode: '', expiryDays: 30 });
      fetchUrls();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to create URL');
    } finally { setCreating(false); }
  };

  const handleCopy = (shortUrl, code) => {
    navigator.clipboard.writeText(shortUrl);
    setCopiedCode(code);
    toast.success('Copied!');
    setTimeout(() => setCopiedCode(null), 2000);
  };

  const handleDelete = async (shortCode) => {
    if (!window.confirm('Delete this URL?')) return;
    try {
      await urlAPI.delete(shortCode);
      toast.success('Deleted!');
      fetchUrls();
    } catch { toast.error('Failed to delete'); }
  };

  return (
    <div style={s.app}>
      <nav style={s.nav}>
        <div style={s.navInner}>
          <h1 style={s.logo}>⚡ LinkSnap</h1>
          <p style={s.tagline}>Fast URL Shortener with Redis Caching</p>
        </div>
      </nav>

      <div style={s.main}>
        {/* Create Form */}
        <div style={s.card}>
          <h2 style={s.cardTitle}>Shorten a URL</h2>
          <form onSubmit={handleCreate} style={s.form}>
            <div style={s.field}>
              <label style={s.label}>Long URL *</label>
              <input style={s.input} placeholder="https://example.com/very/long/url"
                value={form.originalUrl} onChange={e => setForm({...form, originalUrl: e.target.value})} required />
            </div>
            <div style={s.row}>
              <div style={{...s.field, flex: 1}}>
                <label style={s.label}>Custom Code (optional)</label>
                <input style={s.input} placeholder="e.g. my-link"
                  value={form.customCode} onChange={e => setForm({...form, customCode: e.target.value})} />
              </div>
              <div style={{...s.field, width: 140}}>
                <label style={s.label}>Expires in (days)</label>
                <input style={s.input} type="number" min="1" max="365"
                  value={form.expiryDays} onChange={e => setForm({...form, expiryDays: e.target.value})} />
              </div>
            </div>
            <button style={s.btn} type="submit" disabled={creating}>
              {creating ? 'Creating...' : '⚡ Shorten URL'}
            </button>
          </form>
        </div>

        {/* URLs List */}
        <div style={s.card}>
          <h2 style={s.cardTitle}>Recent URLs {urls.length > 0 && <span style={s.badge}>{urls.length}</span>}</h2>
          {loading ? <p style={s.muted}>Loading...</p> : urls.length === 0 ? (
            <p style={s.muted}>No URLs yet. Create your first one above!</p>
          ) : (
            <div style={s.urlList}>
              {urls.map(url => (
                <div key={url.shortCode} style={s.urlCard}>
                  <div style={s.urlMain}>
                    <p style={s.originalUrl}>{url.originalUrl}</p>
                    <div style={s.urlMeta}>
                      <a href={url.shortUrl} target="_blank" rel="noreferrer" style={s.shortUrl}>{url.shortUrl}</a>
                      <span style={s.clicks}>👆 {url.clickCount} clicks</span>
                      {url.expiresAt && <span style={s.expiry}>⏰ Expires {new Date(url.expiresAt).toLocaleDateString()}</span>}
                    </div>
                  </div>
                  <div style={s.urlActions}>
                    <button style={s.copyBtn} onClick={() => handleCopy(url.shortUrl, url.shortCode)}>
                      {copiedCode === url.shortCode ? '✓' : '📋'}
                    </button>
                    <Link to={`/stats/${url.shortCode}`} style={s.statsBtn}>📊</Link>
                    <button style={s.deleteBtn} onClick={() => handleDelete(url.shortCode)}>🗑️</button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* How it works */}
        <div style={s.card}>
          <h2 style={s.cardTitle}>How It Works</h2>
          <div style={s.features}>
            {[
              { icon: '⚡', title: 'Redis Caching', desc: 'Frequently accessed URLs are cached in Redis, reducing redirect latency by up to 60%' },
              { icon: '🔗', title: 'Base62 Encoding', desc: 'Short codes use Base62 encoding (a-z, A-Z, 0-9) for compact, URL-safe identifiers' },
              { icon: '📊', title: 'Click Tracking', desc: 'Every redirect logs the timestamp and IP address for analytics' },
              { icon: '⏰', title: 'TTL Expiration', desc: 'Links automatically expire after the set number of days, stored in both MySQL and Redis' },
            ].map(f => (
              <div key={f.title} style={s.feature}>
                <span style={s.featureIcon}>{f.icon}</span>
                <div>
                  <strong style={s.featureTitle}>{f.title}</strong>
                  <p style={s.featureDesc}>{f.desc}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

const s = {
  app: { minHeight: '100vh', background: '#f0f2f5', fontFamily: 'Inter, sans-serif' },
  nav: { background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', padding: '1.5rem 2rem', color: '#fff' },
  navInner: { maxWidth: 800, margin: '0 auto' },
  logo: { margin: 0, fontSize: 28, fontWeight: 800 },
  tagline: { margin: '4px 0 0', opacity: 0.85, fontSize: 14 },
  main: { maxWidth: 800, margin: '0 auto', padding: '2rem' },
  card: { background: '#fff', borderRadius: 12, padding: '1.5rem', marginBottom: 20, boxShadow: '0 2px 8px rgba(0,0,0,0.08)' },
  cardTitle: { margin: '0 0 1.2rem', fontSize: 18, fontWeight: 700, display: 'flex', alignItems: 'center', gap: 10 },
  badge: { background: '#667eea', color: '#fff', borderRadius: 20, padding: '2px 10px', fontSize: 13 },
  form: { display: 'flex', flexDirection: 'column', gap: 14 },
  field: { display: 'flex', flexDirection: 'column', gap: 6 },
  row: { display: 'flex', gap: 12 },
  label: { fontSize: 13, fontWeight: 600, color: '#374151' },
  input: { padding: '10px 14px', border: '1px solid #d1d5db', borderRadius: 8, fontSize: 14, outline: 'none', fontFamily: 'inherit' },
  btn: { padding: '12px', background: 'linear-gradient(135deg, #667eea, #764ba2)', color: '#fff', border: 'none', borderRadius: 8, fontSize: 15, fontWeight: 700, cursor: 'pointer' },
  urlList: { display: 'flex', flexDirection: 'column', gap: 12 },
  urlCard: { display: 'flex', alignItems: 'center', gap: 12, padding: '12px', background: '#f9fafb', borderRadius: 8, border: '1px solid #e5e7eb' },
  urlMain: { flex: 1, minWidth: 0 },
  originalUrl: { margin: '0 0 4px', fontSize: 13, color: '#374151', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' },
  urlMeta: { display: 'flex', gap: 12, alignItems: 'center', flexWrap: 'wrap' },
  shortUrl: { color: '#667eea', fontSize: 13, fontWeight: 600, textDecoration: 'none' },
  clicks: { fontSize: 12, color: '#6b7280' },
  expiry: { fontSize: 12, color: '#9ca3af' },
  urlActions: { display: 'flex', gap: 6 },
  copyBtn: { padding: '6px 10px', background: '#e0e7ff', border: 'none', borderRadius: 6, cursor: 'pointer', fontSize: 14 },
  statsBtn: { padding: '6px 10px', background: '#fef3c7', border: 'none', borderRadius: 6, cursor: 'pointer', fontSize: 14, textDecoration: 'none' },
  deleteBtn: { padding: '6px 10px', background: '#fee2e2', border: 'none', borderRadius: 6, cursor: 'pointer', fontSize: 14 },
  muted: { color: '#9ca3af', fontSize: 14, textAlign: 'center', padding: '1rem 0' },
  features: { display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 16 },
  feature: { display: 'flex', gap: 12, alignItems: 'flex-start' },
  featureIcon: { fontSize: 24 },
  featureTitle: { fontSize: 14, color: '#111827' },
  featureDesc: { margin: '4px 0 0', fontSize: 12, color: '#6b7280', lineHeight: 1.5 },
};

export default HomePage;
