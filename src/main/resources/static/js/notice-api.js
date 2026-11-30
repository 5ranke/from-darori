window.DaroriNoticeApi = (() => {
  const base = '/api/v1/notices';

  async function request(path) {
    const response = await fetch(path, { headers: { Accept: 'application/json' }, cache: 'no-store' });
    const data = await response.json().catch(() => null);
    if (!response.ok || data?.isSuccess !== true) {
      throw new Error(data?.message || '공지사항을 불러오지 못했습니다.');
    }
    return data.result;
  }

  return {
    list({ category = '', keyword = '', page = 0, size = 6 } = {}) {
      const params = new URLSearchParams({ page, size });
      if (category) params.set('category', category);
      if (keyword) params.set('keyword', keyword);
      return request(`${base}?${params}`);
    },
    get(id) { return request(`${base}/${encodeURIComponent(id)}`); }
  };
})();
