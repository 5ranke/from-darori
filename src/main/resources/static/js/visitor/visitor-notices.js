(() => {
  const api = window.DaroriNoticeApi;
  const dates = new Intl.DateTimeFormat('ko-KR', {
    year: 'numeric', month: '2-digit', day: '2-digit', timeZone: 'Asia/Seoul'
  });
  const filters = [...document.querySelectorAll('.visitor-notices-filters button')];
  const form = document.querySelector('.visitor-notices-search');
  const list = document.querySelector('.visitor-notices-list');
  const status = document.querySelector('.visitor-notices-status');
  const more = document.querySelector('.visitor-notices-more');
  let page = 0;
  let revision = 0;
  let category = '';
  let query = '';
  let closeExpandedNotice;

  function node(tag, className, text) {
    const element = document.createElement(tag);
    if (className) element.className = className;
    if (text) element.textContent = text;
    return element;
  }

  function pinIcon() {
    const namespace = 'http://www.w3.org/2000/svg';
    const icon = document.createElementNS(namespace, 'svg');
    icon.setAttribute('viewBox', '0 0 24 24');
    icon.setAttribute('aria-hidden', 'true');
    const path = document.createElementNS(namespace, 'path');
    path.setAttribute('d', 'm8 16-5 5m15-9 2-2a2 2 0 0 0 0-3l-3-3a2 2 0 0 0-3 0l-2 2-5 1a2 2 0 0 0-1 3l8 8a2 2 0 0 0 3-1z');
    path.setAttribute('fill', 'none');
    path.setAttribute('stroke', 'currentColor');
    path.setAttribute('stroke-width', '2');
    path.setAttribute('stroke-linecap', 'round');
    path.setAttribute('stroke-linejoin', 'round');
    icon.append(path);
    return icon;
  }

  function renderNotice(notice) {
    const item = node('li', 'visitor-notice');
    const row = node('button', 'visitor-notice-row');
    const details = node('div', 'visitor-notice-details');
    row.type = 'button';
    row.id = `notice-${notice.noticeId}`;
    details.id = `${row.id}-details`;
    details.hidden = true;
    row.setAttribute('aria-expanded', 'false');
    row.setAttribute('aria-controls', details.id);
    const label = node('span', 'visitor-notice-category');
    if (notice.isPinned) {
      item.classList.add('visitor-notice--pinned');
      const pinned = node('span', 'visitor-notices-sr-only', '고정 공지 ');
      label.append(pinIcon(), pinned);
    }
    label.append(document.createTextNode(notice.categoryName));
    const date = node('time', '', dates.format(new Date(notice.createdAt)));
    date.dateTime = notice.createdAt;
    row.append(label, node('span', 'visitor-notice-title', notice.title), date);

    const close = node('button', 'visitor-notice-close');
    close.type = 'button';
    close.setAttribute('aria-label', `${notice.title} 본문 접기`);
    const body = node('p');
    details.append(body, close);
    item.append(row, details);

    let detailRequest = 0;
    function collapse() {
      detailRequest++;
      details.hidden = true;
      row.setAttribute('aria-expanded', 'false');
      closeExpandedNotice = undefined;
    }

    row.addEventListener('click', async () => {
      if (!details.hidden) {
        collapse();
        return;
      }
      closeExpandedNotice?.();
      const request = ++detailRequest;
      body.textContent = '공지를 불러오는 중입니다.';
      details.hidden = false;
      row.setAttribute('aria-expanded', 'true');
      closeExpandedNotice = collapse;
      try {
        const detail = await api.get(notice.noticeId);
        if (request === detailRequest) body.textContent = detail.body;
      } catch {
        if (request === detailRequest) body.textContent = '공지를 불러오지 못했습니다. 접은 뒤 다시 열어 주세요.';
      }
    });
    close.addEventListener('click', () => {
      collapse();
      row.focus();
    });
    return item;
  }

  async function renderList(nextPage = 0) {
    const request = ++revision;
    if (nextPage === 0) {
      closeExpandedNotice?.();
      list.replaceChildren();
      more.hidden = true;
    }
    more.disabled = true;
    status.textContent = '공지사항을 불러오는 중입니다.';
    try {
      const result = await api.list({ category, keyword: query, page: nextPage });
      if (request !== revision) return;
      page = result.page;
      list.append(...result.notices.map(renderNotice));
      more.hidden = !result.hasNext;
      status.textContent = list.childElementCount ? '' : '조건에 맞는 공지사항이 없습니다.';
    } catch {
      if (request === revision) status.textContent = '공지사항을 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.';
    } finally {
      if (request === revision) more.disabled = false;
    }
  }

  for (const filter of filters) {
    filter.addEventListener('click', () => {
      category = filter.dataset.category;
      for (const button of filters) button.setAttribute('aria-pressed', String(button === filter));
      renderList();
    });
  }
  form.addEventListener('submit', event => {
    event.preventDefault();
    query = form.elements.query.value.trim();
    renderList();
  });
  more.addEventListener('click', () => renderList(page + 1));
  renderList();
})();
