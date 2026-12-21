const $ = id => document.getElementById(id);

function createRecentTable(students) {
  const table = document.createElement('table');
  table.innerHTML = '<thead><tr><th>Roll Number</th><th>Student Name</th><th>Department</th><th>Percentage</th><th>Result</th></tr></thead>';
  const tbody = document.createElement('tbody');
  students.forEach(student => {
    const tr = document.createElement('tr');
    const values = [student.rollNumber, student.name, student.department, `${student.percentage.toFixed(2)}%`];
    values.forEach(value => { const td = document.createElement('td'); td.textContent = value; tr.appendChild(td); });
    const result = document.createElement('td');
    const badge = document.createElement('span');
    badge.className = `badge badge-${student.result.toLowerCase()}`;
    badge.textContent = student.result;
    result.appendChild(badge); tr.appendChild(result); tbody.appendChild(tr);
  });
  table.appendChild(tbody);
  return table;
}

async function loadDashboard() {
  document.getElementById('today').textContent = new Intl.DateTimeFormat('en-IN', {day:'2-digit',month:'short',year:'numeric'}).format(new Date());
  try {
    const stats = await API.getStatistics();
    $('totalStudents').textContent = stats.totalStudents;
    $('averagePercentage').textContent = `${stats.averagePercentage.toFixed(2)}%`;
    $('highestPercentage').textContent = `${stats.highestPercentage.toFixed(2)}%`;
    $('passedStudents').textContent = stats.passedStudents;
    $('failedStudents').textContent = stats.failedStudents;
    $('dashboardLoading').hidden = true;
    if (stats.recentStudents.length) {
      const tableWrap = $('recentTable');
      tableWrap.replaceChildren(createRecentTable(stats.recentStudents));
      tableWrap.hidden = false;
    } else $('recentEmpty').hidden = false;
  } catch (error) {
    $('dashboardLoading').textContent = '';
    showToast(error.message, 'error');
  }
}
document.addEventListener('DOMContentLoaded', loadDashboard);
