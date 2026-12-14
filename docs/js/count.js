/* Counts visits and downloads as plain daily totals. No cookies, no visitor id, nothing about the person.
   Share links as https://pennymere.pages.dev/?from=whatsapp to see which place brings people. */
(function () {
  'use strict';
  if (location.hostname !== 'pennymere.pages.dev') return;
  if (navigator.doNotTrack === '1' || navigator.globalPrivacyControl || navigator.webdriver) return;
  // Publishable key: made to be public. It can only add to a total, never read one.
  var URL_ = 'https://rzlenoldloktswymuooz.supabase.co/rest/v1/rpc/record_site_event';
  var KEY = 'sb_publishable_Nmlx2jDLhU3d7Xp6bQvAUg_Ur9nx9y1';

  var store = { get: function (k) { try { return sessionStorage.getItem(k); } catch (e) { return null; } },
    set: function (k, v) { try { sessionStorage.setItem(k, v); } catch (e) { /* private mode */ } } };

  function findSource() {
    var q = new URLSearchParams(location.search);
    var tag = q.get('from') || q.get('utm_source');
    if (tag) return tag.toLowerCase().slice(0, 40);
    try {
      var host = new URL(document.referrer).hostname.replace(/^(www|m|l|lm|out|old)\./, '');
      if (host && host !== location.hostname) return host.slice(0, 40);
    } catch (e) { /* no referrer */ }
    return 'direct';
  }

  function send(event) {
    fetch(URL_, {
      method: 'POST', keepalive: true, credentials: 'omit', referrerPolicy: 'no-referrer',
      headers: { 'Content-Type': 'application/json', apikey: KEY },
      body: JSON.stringify({ p_event: event, p_source: source })
    }).catch(function () { /* counting must never get in the way */ });
  }

  // One visit and one download per browser tab, however often the page is reloaded or the button tapped.
  var source = store.get('pm_from');
  if (!source) { source = findSource(); store.set('pm_from', source); send('visit'); }
  document.addEventListener('click', function (e) {
    if (!e.target.closest || !e.target.closest('[data-download]') || store.get('pm_dl')) return;
    store.set('pm_dl', '1');
    send('download');
  });
})();
