(function () {
  var script = document.currentScript;
  var requestId = script && script.dataset ? script.dataset.requestId : "";
  var waitMs = Number(script && script.dataset ? script.dataset.waitMs || 3000 : 3000);
  var requireAny = String(script && script.dataset ? script.dataset.requireAny || "" : "")
    .split(",")
    .map(function (item) {
      return item.trim();
    })
    .filter(Boolean);

  var startedAt = Date.now();
  var timer = setInterval(function () {
    tryRead();
  }, 120);

  tryRead();

  function tryRead() {
    try {
      var payload = window.context || null;
      if (!isReady(payload) && Date.now() - startedAt < waitMs) return;

      clearInterval(timer);
      postPayload(payload);
    } catch (error) {
      clearInterval(timer);
      window.postMessage(
        {
          requestId: requestId,
          error: error.message
        },
        "*"
      );
    }
  }

  function postPayload(payload) {
    try {
      payload = JSON.parse(JSON.stringify(payload));
    } catch (cloneError) {
      // Keep the original payload if it is already structured-clone friendly.
    }

    window.postMessage(
      {
        requestId: requestId,
        payload: payload
      },
      "*"
    );
  }

  function isReady(payload) {
    if (!payload || !payload.result || !payload.result.data) return Date.now() - startedAt >= 1000;
    if (!requireAny.length) return true;

    var data = payload.result.data;
    return requireAny.some(function (key) {
      return Boolean(data[key]);
    });
  }
})();
