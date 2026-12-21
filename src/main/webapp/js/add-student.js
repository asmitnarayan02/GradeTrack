const form = document.getElementById('studentForm');
const fields = ['name','rollNumber','department','mathematics','javaProgramming','databaseManagementSystems','computerNetworks','operatingSystems'];

function setError(name, message) {
  const input = document.getElementById(name);
  const field = input.closest('.field');
  field.classList.toggle('invalid', Boolean(message));
  field.querySelector('.field-error').textContent = message || '';
}
function validate() {
  let valid = true;
  fields.forEach(name => setError(name, ''));
  for (const name of ['name','rollNumber','department']) {
    if (!document.getElementById(name).value.trim()) { setError(name, 'This field is required'); valid = false; }
  }
  for (const name of ['mathematics','javaProgramming','databaseManagementSystems','computerNetworks','operatingSystems']) {
    const input = document.getElementById(name);
    const value = input.value.trim();
    if (value === '' || Number(value) < 0 || Number(value) > 100 || !Number.isInteger(Number(value))) {
      setError(name, 'Enter a whole number from 0 to 100'); valid = false;
    }
  }
  return valid;
}
form.addEventListener('submit', async event => {
  event.preventDefault();
  if (!validate()) { showToast('Please correct the highlighted fields', 'error'); return; }
  const saveButton = document.getElementById('saveButton');
  saveButton.disabled = true;
  saveButton.textContent = 'Saving...';
  const student = {};
  fields.forEach(name => {
    const input = document.getElementById(name);
    student[name] = ['name','rollNumber','department'].includes(name) ? input.value.trim() : Number(input.value);
  });
  try {
    const saved = await API.addStudent(student);
    showToast(`Student ${saved.name} saved successfully`);
    form.reset();
    fields.forEach(name => setError(name, ''));
  } catch (error) {
    showToast(error.message, 'error');
  } finally {
    saveButton.disabled = false;
    saveButton.textContent = 'Save Student';
  }
});
