let students = [];
const loading = document.getElementById('resultsLoading');
const tableWrap = document.getElementById('resultsTable');
const empty = document.getElementById('resultsEmpty');

function createResultsTable(records) {
  const table = document.createElement('table');
  table.innerHTML = '<thead><tr><th>Roll Number</th><th>Student Name</th><th>Department</th><th>Total Marks</th><th>Percentage</th><th>Grade</th><th>Result</th><th>Actions</th></tr></thead>';
  const tbody = document.createElement('tbody');
  records.forEach(student => {
    const tr = document.createElement('tr');
    const values = [student.rollNumber, student.name, student.department, `${student.total}/500`, `${student.percentage.toFixed(2)}%`];
    values.forEach(value => { const td = document.createElement('td'); td.textContent = value; tr.appendChild(td); });
    const grade = document.createElement('td'); const gradeBadge = document.createElement('span'); gradeBadge.className = 'grade-badge'; gradeBadge.textContent = student.grade; grade.appendChild(gradeBadge); tr.appendChild(grade);
    const result = document.createElement('td'); const badge = document.createElement('span'); badge.className = `badge badge-${student.result.toLowerCase()}`; badge.textContent = student.result; result.appendChild(badge); tr.appendChild(result);
    const actions = document.createElement('td'); actions.className = 'action-group';
    const view = document.createElement('a'); view.className = 'btn btn-outline btn-sm'; view.textContent = 'View Details'; view.href = `result-details.html?roll=${encodeURIComponent(student.rollNumber)}`;
    const remove = document.createElement('button'); remove.className = 'btn btn-danger btn-sm'; remove.textContent = 'Delete';
    remove.addEventListener('click', () => deleteStudent(student.rollNumber));
    actions.append(view, remove); tr.appendChild(actions); tbody.appendChild(tr);
  });
  table.appendChild(tbody);
  return table;
}

async function deleteStudent(rollNumber) {
  if (!window.confirm(`Delete student ${rollNumber}? This cannot be undone.`)) return;
  try {
    await API.deleteStudent(rollNumber);
    showToast('Student deleted successfully');
    await loadResults();
  } catch (error) { showToast(error.message, 'error'); }
}

function render() {
  const query = document.getElementById('searchInput').value.trim().toLowerCase();
  const status = document.getElementById('statusFilter').value;
  const sort = document.getElementById('sortSelect').value;
  let records = students.filter(student =>
    (!query || student.rollNumber.toLowerCase().includes(query) || student.name.toLowerCase().includes(query)) &&
    (status === 'all' || student.result === status));
  if (sort === 'percentage-desc') records.sort((a,b) => b.percentage-a.percentage);
  if (sort === 'percentage-asc') records.sort((a,b) => a.percentage-b.percentage);
  if (sort === 'roll') records.sort((a,b) => a.rollNumber.localeCompare(b.rollNumber));
  loading.hidden = true;
  if (records.length) { tableWrap.replaceChildren(createResultsTable(records)); tableWrap.hidden = false; empty.hidden = true; }
  else { tableWrap.hidden = true; empty.hidden = false; }
}
async function loadResults() {
  loading.hidden = false;
  try { students = await API.getStudents(); render(); }
  catch (error) { loading.textContent = ''; showToast(error.message, 'error'); }
}
document.getElementById('searchInput').addEventListener('input', render);
document.getElementById('statusFilter').addEventListener('change', render);
document.getElementById('sortSelect').addEventListener('change', render);
document.addEventListener('DOMContentLoaded', loadResults);
