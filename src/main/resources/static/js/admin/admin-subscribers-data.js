window.DaroriAdminSubscribersData = (() => {
  const base = '/api/v1/admin/subscribers';
  const request = window.DaroriAdminAuth.request;

  function validate(input) {
    const errors = {};
    const email = input.email.trim();
    if (input.name.trim().length > 100) errors.name = '이름은 최대 100자까지 입력해 주세요.';
    if (!email) errors.email = '이메일을 입력해 주세요.';
    else if (email.length > 254) errors.email = '이메일은 최대 254자까지 입력해 주세요.';
    else if (!/^[^\s@]+@[^\s@]+$/.test(email)) errors.email = '올바른 이메일 형식을 입력해 주세요.';
    return errors;
  }

  return {
    validate,
    list(page, size) { return request(`${base}?${new URLSearchParams({ page, size })}`); },
    async create(input) {
      try {
        return await request(base, { method: 'POST', body: { name: input.name.trim(), email: input.email.trim() } });
      } catch (error) {
        if (error.code === 'SUBSCRIBER4091') error.fields = { email: error.message };
        throw error;
      }
    },
    remove(id) { return request(`${base}/${encodeURIComponent(id)}`, { method: 'DELETE' }); }
  };
})();
