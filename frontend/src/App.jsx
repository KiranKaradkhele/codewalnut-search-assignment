import React, { useEffect, useRef, useState } from 'react';

const PAGE_SIZE = 20;
export default function App() {
  const [query, setQuery] = useState('');
  const [category, setCategory] = useState('');
  const [debouncedQuery, setDebouncedQuery] = useState('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState({ items: [], total: 0, totalPages: 0 });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const requestId = useRef(0);

  useEffect(() => {
    const timer = setTimeout(() => { setDebouncedQuery(query); setPage(0); }, 300);
    return () => clearTimeout(timer);
  }, [query]);

  useEffect(() => {
    const controller = new AbortController();
    const id = ++requestId.current;
    const params = new URLSearchParams({ q: debouncedQuery, page: String(page), size: String(PAGE_SIZE) });
    if (category) params.set('category', category);
    setLoading(true); setError('');
    fetch(`/api/products/search?${params}`, { signal: controller.signal })
      .then(async response => {
        if (!response.ok) throw new Error((await response.json().catch(() => ({}))).message || `Request failed (${response.status})`);
        return response.json();
      })
      .then(result => { if (id === requestId.current) setData(result); })
      .catch(err => { if (err.name !== 'AbortError' && id === requestId.current) setError(err.message); })
      .finally(() => { if (id === requestId.current) setLoading(false); });
    return () => controller.abort();
  }, [debouncedQuery, category, page]);

  const changeCategory = value => { setCategory(value); setPage(0); };
  return <main className="container py-5">
    <header className="mb-4"><p className="eyebrow mb-1">CATALOG</p><h1 className="h2 mb-1">Product search</h1><p className="text-secondary">Find active products by name or category.</p></header>
    <section className="card shadow-sm border-0 p-3 p-md-4">
      <div className="row g-3 align-items-end">
        <div className="col-12 col-md-8"><label htmlFor="product-query" className="form-label">Product name prefix</label><input id="product-query" className="form-control" value={query} maxLength="80" onChange={e => setQuery(e.target.value)} placeholder="Try alpha or A+B" /></div>
        <div className="col-12 col-md-4"><label htmlFor="category" className="form-label">Category</label><select id="category" className="form-select" value={category} onChange={e => changeCategory(e.target.value)}><option value="">All categories</option><option value="TOOLS">Tools</option><option value="OFFICE">Office</option><option value="ELECTRONICS">Electronics</option></select></div>
      </div>
      <div className="d-flex justify-content-between align-items-center mt-4 mb-2"><span className="fw-semibold" aria-live="polite">{loading ? 'Searching…' : `${data.total} products found`}</span><span className="small text-secondary">{data.totalPages ? `Page ${page + 1} of ${data.totalPages}` : ''}</span></div>
      {error && <div className="alert alert-danger" role="alert">Could not load products: {error}</div>}
      {!error && !loading && data.items.length === 0 && <div className="empty-state text-center py-5"><h2 className="h5">No products found</h2><p className="text-secondary mb-0">Try another name or category.</p></div>}
      {data.items.length > 0 && <div className="table-responsive"><table className="table align-middle"><thead><tr><th scope="col">Product</th><th scope="col">Category</th><th scope="col" className="text-end">Price</th></tr></thead><tbody>{data.items.map(item => <tr key={item.id}><td><span className="fw-semibold">{item.name}</span><small className="d-block text-secondary">{item.id}</small></td><td><span className="badge text-bg-light">{item.category}</span></td><td className="text-end">{new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(item.priceCents / 100)}</td></tr>)}</tbody></table></div>}
      <div className="d-flex justify-content-between mt-3"><button className="btn btn-outline-secondary" disabled={page === 0 || loading} onClick={() => setPage(p => p - 1)}>Previous</button><button className="btn btn-primary" disabled={loading || page + 1 >= data.totalPages} onClick={() => setPage(p => p + 1)}>Next</button></div>
    </section>
    <p className="text-secondary small mt-3">Search is performed and paginated on the server.</p>
  </main>;
}
