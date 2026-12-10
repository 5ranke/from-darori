(() => {
  if (!window.crypto?.randomUUID || !window.IntersectionObserver ||
      new URLSearchParams(location.search).get('preview') === 'sample') return;

  const visitId = crypto.randomUUID();
  const pending = [];
  const seen = new Set();
  const targets = new Map();
  const visibleBodies = new Set();
  const dwell = new Map();
  const idleLimitMs = 30000;
  let lastInputAt = performance.now();
  let previousSample;
  let previousSampleAt = lastInputAt;

  function record(story, target, type, durationMs = 0) {
    if (type !== 'ACTIVE_TIME') {
      const key = [story.publishedStoryId, story.surface, target, type].join(':');
      if (seen.has(key)) return;
      seen.add(key);
    }
    pending.push({ id: crypto.randomUUID(), ...story, target, type, durationMs });
  }

  function flush() {
    for (const [story, duration] of dwell) {
      record(story, 'BODY', 'ACTIVE_TIME', Math.round(duration));
    }
    dwell.clear();

    while (pending.length) {
      const events = pending.splice(0, 32);
      const retry = () => pending.unshift(...events.slice(0, Math.max(0, 128 - pending.length)));
      fetch('/api/v1/story-analytics/events', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ visitId, events }),
        keepalive: true,
        credentials: 'omit'
      }).then(response => {
        if (response.status >= 500) retry();
      }).catch(retry);
    }
  }

  function inOpenSurface(node) {
    const modal = document.querySelector('dialog:modal');
    return node.isConnected && (!modal || modal.contains(node)) && !node.closest('dialog:not([open])');
  }

  function trackVisible(node, onVisible, onHidden) {
    targets.set(node, { onVisible, onHidden });
    observer.observe(node);
    return () => {
      observer.unobserve(node);
      targets.delete(node);
      onHidden?.();
    };
  }

  const observer = new IntersectionObserver(entries => {
    for (const entry of entries) {
      const target = targets.get(entry.target);
      if (entry.isIntersecting && entry.intersectionRect.height > 0 &&
          !document.hidden && inOpenSurface(entry.target)) {
        target?.onVisible();
      } else {
        target?.onHidden?.();
      }
    }
  });

  function trackClick(node, story, target) {
    const click = event => {
      if (event.type === 'auxclick' && (node.tagName !== 'A' || event.button !== 1)) return;
      record(story, target, 'IMPRESSION');
      record(story, target, 'CLICK');
      flush();
    };
    node.addEventListener('click', click);
    node.addEventListener('auxclick', click);
    return () => {
      node.removeEventListener('click', click);
      node.removeEventListener('auxclick', click);
    };
  }

  function trackCard(card, button, publishedStoryId, surface) {
    if (!publishedStoryId) return () => {};
    const story = { publishedStoryId, surface };
    const stopExposure = trackVisible(card, () => record(story, 'CARD', 'IMPRESSION'));
    const stopClick = trackClick(button, story, 'CARD');
    return () => {
      stopExposure();
      stopClick();
    };
  }

  function trackBody(body, link, publishedStoryId, surface) {
    if (!publishedStoryId || !body.textContent.trim()) return () => {};
    const story = { publishedStoryId, surface };
    const bodyTarget = { story, body };
    const stopExposure = trackVisible(body, () => {
      record(story, 'BODY', 'IMPRESSION');
      visibleBodies.add(bodyTarget);
    }, () => visibleBodies.delete(bodyTarget));

    const end = document.createElement('span');
    end.setAttribute('aria-hidden', 'true');
    end.className = 'story-analytics-end';
    body.append(end);
    const stopEnd = trackVisible(end, () => {
      record(story, 'BODY', 'IMPRESSION');
      record(story, 'BODY', 'BODY_END');
    });
    const stopLinkExposure = link && trackVisible(link, () => record(story, 'LINK', 'IMPRESSION'));
    const stopLinkClick = link && trackClick(link, story, 'LINK');
    return () => {
      stopExposure();
      stopEnd();
      stopLinkExposure?.();
      stopLinkClick?.();
      end.remove();
      flush();
    };
  }

  function bodyAtReadingPosition() {
    const center = window.innerHeight / 2;
    let nearest;
    let distance = Infinity;
    for (const target of visibleBodies) {
      if (!inOpenSurface(target.body)) continue;
      const rect = target.body.getBoundingClientRect();
      const dialog = target.body.closest('dialog')?.getBoundingClientRect();
      const top = Math.max(0, rect.top, dialog?.top ?? 0);
      const bottom = Math.min(window.innerHeight, rect.bottom, dialog?.bottom ?? window.innerHeight);
      if (bottom - top < 2) continue;
      const y = Math.min(bottom - 1, Math.max(top + 1, center));
      const x = (Math.max(0, rect.left) + Math.min(window.innerWidth, rect.right)) / 2;
      const offset = Math.abs(y - center);
      if (offset < distance && target.body.contains(document.elementFromPoint(x, y))) {
        nearest = target;
        distance = offset;
      }
    }
    return nearest;
  }

  setInterval(() => {
    const now = performance.now();
    const current = !document.hidden && now - lastInputAt < idleLimitMs ? bodyAtReadingPosition() : undefined;
    if (current && current === previousSample) {
      const elapsed = Math.min(now - previousSampleAt, 1000);
      dwell.set(current.story, (dwell.get(current.story) || 0) + elapsed);
    }
    previousSample = current;
    previousSampleAt = now;
  }, 1000);

  for (const type of ['scroll', 'pointerdown', 'keydown']) {
    window.addEventListener(type, event => {
      if (event.isTrusted) lastInputAt = performance.now();
    }, { capture: true, passive: true });
  }

  setInterval(flush, 5000);
  document.addEventListener('visibilitychange', () => {
    previousSample = undefined;
    if (document.hidden) {
      flush();
      return;
    }
    lastInputAt = performance.now();
    for (const node of targets.keys()) {
      observer.unobserve(node);
      observer.observe(node);
    }
  });
  window.addEventListener('pagehide', flush);
  window.DaroriStoryAnalytics = { trackCard, trackBody };
})();
