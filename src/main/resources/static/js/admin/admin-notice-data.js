window.DaroriAdminNoticeData = (() => {
  const base = '/api/v1/admin/notices';
  const request = window.DaroriAdminAuth.request;
  const publicApi = window.DaroriNoticeApi;
  const categories = Object.freeze({ GUIDE: '안내', NEWS: '소식', PROGRAM: '프로그램', CLOSED: '마감' });

  function validate(input) {
    const errors = {};
    if (!input.title.trim()) errors.title = '제목을 입력해 주세요.';
    else if (input.title.trim().length > 80) errors.title = '제목은 최대 80자까지 입력할 수 있습니다.';
    if (!Object.hasOwn(categories, input.category)) errors.category = '카테고리를 선택해 주세요.';
    if (!input.body.trim()) errors.body = '내용을 입력해 주세요.';
    return errors;
  }

  const payload = input => ({ ...input, title: input.title.trim() });
  const path = id => `${base}/${encodeURIComponent(id)}`;

  return {
    categories, validate,
    async list({ query, page, pageSize }) {
      const load = number => publicApi.list({ keyword: query, page: number - 1, size: pageSize });
      let result = await load(page);
      const pages = Math.max(1, result.totalPages);
      if (page > pages && result.totalPages > 0) result = await load(pages);
      return { items: result.notices, total: result.totalElements, page: Math.min(page, pages), pages };
    },
    get: publicApi.get,
    create(input) { return request(base, { method: 'POST', body: payload(input) }); },
    update(id, input) { return request(path(id), { method: 'PATCH', body: payload(input) }); },
    setPinned(id, isPinned) { return request(path(id), { method: 'PATCH', body: { isPinned } }); },
    remove(id) { return request(path(id), { method: 'DELETE' }); }
  };
})();
