(() => {
  const form = document.getElementById('newsletter-quiz-form');
  const issue = document.getElementById('newsletter-quiz-issue');
  const question = document.getElementById('newsletter-quiz-question');
  const choice = document.getElementById('newsletter-quiz-choice');
  const hint = document.getElementById('newsletter-quiz-hint');
  const submit = document.getElementById('newsletter-quiz-submit');
  const status = document.getElementById('newsletter-quiz-status');
  const token = window.location.hash.slice(1);

  async function request(action) {
    const response = await fetch(`/api/v1/newsletter-quiz/${action}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
      body: JSON.stringify({ token })
    });
    if (response.status === 404 || response.status === 400) {
      return null;
    }
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    const { isSuccess, result } = await response.json();
    if (!isSuccess || !result) throw new Error('Invalid quiz response');
    return result;
  }

  function render(result) {
    if (!result) {
      form.hidden = true;
      status.textContent = '사용할 수 없는 링크예요. 받은 뉴스레터에서 답을 다시 선택해 주세요.';
      return;
    }
    issue.textContent = result.newsletterTitle;
    question.textContent = `Q. ${result.question}`;
    choice.textContent = result.choice;
    form.hidden = false;
    const answered = typeof result.correct === 'boolean';
    hint.hidden = submit.hidden = answered;
    if (answered) {
      status.textContent = result.correct ? '정답이에요! 응답을 기록했어요.' : '오답이에요. 응답을 기록했어요.';
    } else {
      status.textContent = '';
    }
  }

  form.addEventListener('submit', async event => {
    event.preventDefault();
    if (submit.disabled || submit.hidden || form.hidden) return;
    submit.disabled = true;
    status.textContent = '답을 제출하고 있어요.';
    try {
      render(await request('answer'));
    } catch {
      status.textContent = '답을 제출하지 못했어요. 잠시 후 다시 시도해 주세요.';
    } finally {
      submit.disabled = false;
    }
  });

  async function load() {
    if (!/^[\da-f-]{36}\.[01]\.[A-Za-z0-9_-]{43}$/.test(token)) {
      render(null);
      return;
    }
    status.textContent = '퀴즈를 확인하고 있어요.';
    try {
      render(await request('preview'));
    } catch {
      status.textContent = '퀴즈를 불러오지 못했어요. 잠시 후 페이지를 새로고침해 주세요.';
    }
  }

  load();
})();
