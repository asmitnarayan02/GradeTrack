const SUBJECTS = [
  ['Mathematics','mathematics'], ['Java Programming','javaProgramming'],
  ['Database Management Systems','databaseManagementSystems'], ['Computer Networks','computerNetworks'],
  ['Operating Systems','operatingSystems']
];

async function loadDetails() {
  const roll = new URLSearchParams(window.location.search).get('roll');
  if (!roll) {
    document.getElementById('detailsLoading').textContent = 'No roll number specified.';
    return;
  }
  try {
    const student = await API.getStudent(roll);
    const content = document.getElementById('detailsContent');
    content.replaceChildren();
    const header = document.createElement('div'); header.className = 'sheet-header';
    const brand = document.createElement('p'); brand.className = 'eyebrow'; brand.textContent = 'GradeTrack Academic Result';
    const name = document.createElement('h2'); name.textContent = student.name;
    header.append(brand, name);
    content.appendChild(header);
    const info = document.createElement('div'); info.className = 'sheet-grid';
    [['Roll Number',student.rollNumber],['Department',student.department],['Academic Result',student.result]].forEach(([label,value]) => {
      const item = document.createElement('div'); const small = document.createElement('small'); small.textContent = label;
      const strong = document.createElement('strong'); strong.textContent = value; item.append(small,strong); info.appendChild(item);
    });
    content.appendChild(info);
    const marks = document.createElement('div'); marks.className = 'marks-grid';
    SUBJECTS.forEach(([label,key]) => {
      const card = document.createElement('div'); card.className = 'mark-card';
      const small = document.createElement('small'); small.textContent = label;
      const strong = document.createElement('strong'); strong.textContent = `${student[key]} / 100`;
      card.append(small,strong); marks.appendChild(card);
    });
    content.appendChild(marks);
    const summary = document.createElement('div'); summary.className = 'summary-row';
    [['Total Marks',`${student.total} / 500`],['Percentage',`${student.percentage.toFixed(2)}%`],['Grade',student.grade],['Status',student.result]].forEach(([label,value]) => {
      const item = document.createElement('div'); const small = document.createElement('small'); small.textContent = label;
      const strong = document.createElement('strong'); strong.textContent = value; item.append(strong,small); summary.appendChild(item);
    });
    content.appendChild(summary);
    document.getElementById('detailsLoading').hidden = true;
    content.hidden = false;
  } catch (error) {
    document.getElementById('detailsLoading').textContent = error.message;
  }
}
document.addEventListener('DOMContentLoaded', loadDetails);
