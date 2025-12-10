document.addEventListener('DOMContentLoaded', () => {
  const modal = document.getElementById('configModal');
  if (!modal) return;
  modal.addEventListener('show.bs.modal', event => {
    const button = event.relatedTarget;
    const nodeId = button?.getAttribute('data-node-id');
    const form = document.getElementById('configForm');
    const fields = document.getElementById('configFields');
    if (!nodeId || !form || !fields) return;

    // Build fields for known node types with cfg.* names
    fields.innerHTML = '';
    // dynamic minimal fields to demonstrate
    fields.insertAdjacentHTML('beforeend', `
      <div class="mb-2"><label>Default Text (INPUT)</label>
      <input class="form-control" name="cfg.defaultText" placeholder="Used if run input is empty"></div>
      <div class="mb-2"><label>Store MaxLen (STORE)</label>
      <input class="form-control" name="cfg.maxLen" placeholder="400"></div>
      <div class="mb-2"><label>Store Source (STORE)</label>
      <input class="form-control" name="cfg.source" placeholder="manual"></div>
      <div class="mb-2"><label>RAG topK</label>
      <input class="form-control" name="cfg.topK" placeholder="5"></div>
      <div class="mb-2"><label>Memory user text</label>
      <input class="form-control" name="cfg.user" placeholder="optional user text to store"></div>
    `);

    form.setAttribute('action', window.location.pathname + `/nodes/${nodeId}/config`);
  });
});
