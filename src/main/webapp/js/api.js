const API = (() => {
  const base = `${window.location.pathname.replace(/[^/]*$/, '')}api`;
  async function request(path, options = {}) {
    const response = await fetch(`${base}${path}`, {
      ...options,
      headers: {'Content-Type': 'application/json', ...(options.headers || {})}
    });
    const data = await response.json().catch(() => ({}));
    if (!response.ok) throw new Error(data.error || `Request failed (${response.status})`);
    return data;
  }
  return {
    getStudents: () => request('/students'),
    getStudent: rollNumber => request(`/students/${encodeURIComponent(rollNumber)}`),
    addStudent: student => request('/students', {method:'POST', body:JSON.stringify(student)}),
    deleteStudent: rollNumber => request(`/students/${encodeURIComponent(rollNumber)}`, {method:'DELETE'}),
    getStatistics: () => request('/statistics')
  };
})();

function showToast(message, type = 'success') {
  const toast = document.getElementById('toast');
  if (!toast) return;
  toast.textContent = message;
  toast.className = `toast show ${type}`;
  clearTimeout(showToast.timer);
  showToast.timer = setTimeout(() => toast.className = 'toast', 3500);
}
