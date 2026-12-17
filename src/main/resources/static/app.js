
const API = 'https://studentgradertrackerweb.onrender.com';
const $ = selector => document.querySelector(selector);

let currentPage = 'dashboard';
let students = [];
let subjects = [];
let semesters = [];

const endpoints = {
 students: '/api/students',
 subjects: '/api/subjects',
 semesters: '/api/semesters'
};

function toast(message) {
 const element = $('#toast');
 element.textContent = message;
 element.classList.add('show');

 setTimeout(() => element.classList.remove('show'), 2600);
}

async function request(url, options = {}) {
 const response = await fetch(API + url, {
  ...options,
  headers: {
   'Content-Type': 'application/json',
   ...(options.headers || {})
  }
 });

 const text = await response.text();
 let data = null;

 try {
  data = text ? JSON.parse(text) : null;
 } catch {
  data = text;
 }

 if (!response.ok) {
  throw new Error(
      data?.message || data?.error || `Request failed (${response.status})`
  );
 }

 return data;
}

function arr(data) {
 return Array.isArray(data) ? data : (data?.content || []);
}

function esc(value) {
 return String(value ?? '').replace(/[&<>"']/g, character => ({
  '&': '&amp;',
  '<': '&lt;',
  '>': '&gt;',
  '"': '&quot;',
  "'": '&#39;'
 })[character]);
}

async function loadBase() {
 [students, subjects, semesters] = await Promise.all([
  request('/api/students').then(arr),
  request('/api/subjects').then(arr),
  request('/api/semesters').then(arr)
 ]);
}

function page(title, html) {
 $('#pageTitle').textContent = title;
 $('#pageContent').innerHTML = html;

 document.querySelectorAll('.nav-link').forEach(button => {
  button.classList.toggle(
      'active',
      button.dataset.page === currentPage
  );
 });
}

function stats() {
 return `
        <div class="stats">

            <div class="stat-card">
                <div class="stat-icon">♙</div>
                <div>
                    <div class="stat-label">Total Students</div>
                    <div class="stat-value">${students.length}</div>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon">▤</div>
                <div>
                    <div class="stat-label">Total Subjects</div>
                    <div class="stat-value">${subjects.length}</div>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon">▣</div>
                <div>
                    <div class="stat-label">Total Semesters</div>
                    <div class="stat-value">${semesters.length}</div>
                </div>
            </div>

            <div class="stat-card">
                <div class="stat-icon">🏆</div>
                <div>
                    <div class="stat-label">Academic Portal</div>
                    <div class="stat-value">Ready</div>
                </div>
            </div>

        </div>
    `;
}

function dashboard() {
 page('Dashboard', `
        ${stats()}

        <div class="panel">
            <div class="panel-head">
                <h3>Recent Students</h3>
                <button class="btn btn-primary" onclick="go('students')">
                    View Students →
                </button>
            </div>

            ${studentTable(students.slice(0, 6), false)}
        </div>

        <div class="two-col">

            <div class="panel">
                <div class="panel-head">
                    <h3>Quick Actions</h3>
                </div>

                <div class="toolbar">
                    <button class="btn btn-primary"
                        onclick="openForm('students')">
                        + Add Student
                    </button>

                    <button class="btn btn-light"
                        onclick="go('marks')">
                        Enter Marks
                    </button>

                    <button class="btn btn-light"
                        onclick="go('results')">
                        View Results
                    </button>
                </div>
            </div>

            <div class="panel">
                <div class="panel-head">
                    <h3>System Overview</h3>
                </div>

                <p class="muted">
                    Manage student records, subjects, semesters,
                    marks, results and rankings from one place.
                </p>
            </div>

        </div>
    `);
}

function studentTable(rows, actions = true) {
 if (!rows.length) {
  return '<div class="empty">No student records found.</div>';
 }

 return `
        <div class="table-wrap">
            <table>
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Roll Number</th>
                        ${actions ? '<th>Actions</th>' : ''}
                    </tr>
                </thead>

                <tbody>
                    ${rows.map((student, index) => `
                        <tr>
                            <td>${index + 1}</td>
                            <td><b>${esc(student.name)}</b></td>
                            <td>${esc(student.email)}</td>
                            <td>
                                <span class="pill">
                                    ${esc(student.rollNumber)}
                                </span>
                            </td>

                            ${actions ? `
                                <td>
                                    <button class="btn btn-light btn-small"
                                        onclick='editRecord("students", ${JSON.stringify(student).replace(/'/g, '&#39;')})'>
                                        Edit
                                    </button>

                                    <button class="btn btn-danger btn-small"
                                        onclick="removeRecord('students', ${student.id})">
                                        Delete
                                    </button>
                                </td>
                            ` : ''}
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        </div>
    `;
}

const configs = {
 students: {
  title: 'Students',
  fields: [
   ['name', 'Student Name', 'text'],
   ['email', 'Email Address', 'email'],
   ['rollNumber', 'Roll Number', 'text']
  ]
 },

 subjects: {
  title: 'Subjects',
  fields: [
   ['subjectName', 'Subject Name', 'text'],
   ['subjectCode', 'Subject Code', 'text'],
   ['credits', 'Credits', 'number'],
   ['description', 'Description', 'text']
  ]
 },

 semesters: {
  title: 'Semesters',
  fields: [
   ['semesterNumber', 'Semester Number', 'number'],
   ['academicYear', 'Academic Year', 'text'],
   ['semesterName', 'Semester Name', 'text']
  ]
 }
};

function listPage(type, rows) {
 const config = configs[type];

 page(config.title, `
        <div class="page-heading">
            <div>
                <h2>${config.title} Management</h2>
                <p>View and manage ${config.title.toLowerCase()} records.</p>
            </div>

            <button class="btn btn-primary"
                onclick="openForm('${type}')">
                + Add ${config.title.slice(0, -1)}
            </button>
        </div>

        <div class="panel">
            <div class="toolbar">
                <input
                    id="filterInput"
                    class="field search"
                    placeholder="Search ${config.title.toLowerCase()}..."
                    oninput="filterTable('${type}')">
            </div>

            <div id="listTable">
                ${type === 'students'
     ? studentTable(rows)
     : genericTable(type, rows)}
            </div>
        </div>
    `);
}

function genericTable(type, rows) {
 if (!rows.length) {
  return '<div class="empty">No records found.</div>';
 }

 const config = configs[type];

 return `
        <div class="table-wrap">
            <table>
                <thead>
                    <tr>
                        <th>#</th>
                        ${config.fields.map(field =>
     `<th>${field[1]}</th>`
 ).join('')}
                        <th>Actions</th>
                    </tr>
                </thead>

                <tbody>
                    ${rows.map((record, index) => `
                        <tr>
                            <td>${index + 1}</td>

                            ${config.fields.map(field => {
  const key = field[0];
  const value = record[key] ??
      record[key === 'subjectName' ? 'name' : key];

  return `<td>${esc(value)}</td>`;
 }).join('')}

                            <td>
                                <button class="btn btn-light btn-small"
                                    onclick='editRecord("${type}", ${JSON.stringify(record).replace(/'/g, '&#39;')})'>
                                    Edit
                                </button>

                                <button class="btn btn-danger btn-small"
                                    onclick="removeRecord('${type}', ${record.id})">
                                    Delete
                                </button>
                            </td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        </div>
    `;
}

function filterTable(type) {
 const query = $('#filterInput').value.toLowerCase();

 const data = {
  students,
  subjects,
  semesters
 }[type];

 const rows = data.filter(record =>
     JSON.stringify(record).toLowerCase().includes(query)
 );

 $('#listTable').innerHTML =
     type === 'students'
         ? studentTable(rows)
         : genericTable(type, rows);
}

function openForm(type, record = {}) {
 const config = configs[type];

 $('#modalTitle').textContent =
     (record.id ? 'Edit ' : 'Add ') + config.title.slice(0, -1);

 $('#formFields').innerHTML = config.fields.map(field => `
        <div class="form-field">
            <label>${field[1]}</label>

            <input
                name="${field[0]}"
                type="${field[2]}"
                ${field[2] === 'number' ? 'step="any"' : ''}
                value="${esc(record[field[0]] ?? '')}"
                required>
        </div>
    `).join('');

 $('#recordForm').dataset.type = type;
 $('#recordForm').dataset.id = record.id || '';

 $('#modal').classList.remove('hidden');
}

function editRecord(type, record) {
 openForm(type, record);
}

function closeModal() {
 $('#modal').classList.add('hidden');
}

$('#recordForm').addEventListener('submit', async event => {
 event.preventDefault();

 const form = event.currentTarget;
 const type = form.dataset.type;
 const id = form.dataset.id;

 const body = Object.fromEntries(new FormData(form).entries());

 if (type === 'subjects') {
  body.credits = Number(body.credits);
 }

 if (type === 'semesters') {
  body.semesterNumber = Number(body.semesterNumber);
 }

 try {
  await request(
      endpoints[type] + (id ? '/' + id : ''),
      {
       method: id ? 'PUT' : 'POST',
       body: JSON.stringify(body)
      }
  );

  closeModal();
  toast('Record saved successfully');
  await refresh();

 } catch (error) {
  toast(error.message);
 }
});

async function removeRecord(type, id) {
 if (!confirm('Are you sure you want to delete this record?')) {
  return;
 }

 try {
  await request(endpoints[type] + '/' + id, {
   method: 'DELETE'
  });

  toast('Record deleted');
  await refresh();

 } catch (error) {
  toast(error.message);
 }
}

function options(items, labelFunction) {
 return items.map(item => `
        <option value="${item.id}">
            ${esc(labelFunction(item))}
        </option>
    `).join('');
}

async function marksPage() {
 page('Marks', `
        <div class="page-heading">
            <div>
                <h2>Marks Management</h2>
                <p>Enter marks for a student, subject and semester.</p>
            </div>
        </div>

        <div class="panel">
            <div class="panel-head">
                <h3>Enter Student Marks</h3>
            </div>

            <form id="marksForm" class="form-grid">

                <div class="form-field">
                    <label>Student</label>
                    <select class="select" name="studentId" required>
                        ${options(students, student =>
     student.name + ' — ' + student.rollNumber)}
                    </select>
                </div>

                <div class="form-field">
                    <label>Semester</label>
                    <select class="select" name="semesterId" required>
                        ${options(semesters, semester =>
     semester.semesterName ||
     ('Semester ' + semester.semesterNumber))}
                    </select>
                </div>

                <div class="form-field">
                    <label>Subject</label>
                    <select class="select" name="subjectId" required>
                        ${options(subjects, subject =>
     (subject.subjectName || subject.name) +
     ' — ' + (subject.subjectCode || ''))}
                    </select>
                </div>

                <div class="form-field">
                    <label>Marks Obtained</label>
                    <input name="marksObtained"
                        type="number" step="any" min="0" required>
                </div>

                <div class="form-field">
                    <label>Maximum Marks</label>
                    <input name="maxMarks"
                        type="number" step="any" min="1"
                        value="100" required>
                </div>

                <div class="form-field full">
                    <button class="btn btn-primary">Save Marks</button>
                </div>

            </form>
        </div>

        <div class="panel">
            <div class="panel-head">
                <h3>View Student Marks</h3>
            </div>

            <div class="toolbar">
                <select id="marksStudent" class="select">
                    ${options(students, student =>
     student.name + ' — ' + student.rollNumber)}
                </select>

                <button class="btn btn-primary" onclick="viewMarks()">
                    Load Marks
                </button>
            </div>

            <div id="marksResult" class="muted">
                Select a student to view marks.
            </div>
        </div>
    `);

 $('#marksForm').addEventListener('submit', saveMarks);
}

async function saveMarks(event) {
 event.preventDefault();

 const data = Object.fromEntries(
     new FormData(event.currentTarget).entries()
 );

 const { studentId, semesterId, subjectId, ...body } = data;

 body.marksObtained = Number(body.marksObtained);
 body.maxMarks = Number(body.maxMarks);

 try {
  await request(
      `/api/marks/student/${studentId}/semester/${semesterId}/subject/${subjectId}`,
      {
       method: 'POST',
       body: JSON.stringify(body)
      }
  );

  toast('Marks saved');
  event.target.reset();

 } catch (error) {
  toast(error.message);
 }
}

async function viewMarks() {
 const id = $('#marksStudent').value;

 try {
  const data = await request('/api/marks/student/' + id);
  const rows = arr(data);

  $('#marksResult').innerHTML = rows.length ? `
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Subject</th>
                            <th>Semester</th>
                            <th>Marks</th>
                            <th>Percentage</th>
                        </tr>
                    </thead>

                    <tbody>
                        ${rows.map(mark => `
                            <tr>
                                <td>
                                    ${esc(
      mark.subjectName ||
      mark.subject?.subjectName ||
      mark.subjectId ||
      'Subject'
  )}
                                </td>

                                <td>${esc(mark.semesterId)}</td>

                                <td>
                                    ${esc(mark.marksObtained)}
                                    /
                                    ${esc(mark.maxMarks)}
                                </td>

                                <td>
                                    <span class="pill">
                                        ${esc(mark.percentage ?? '—')}%
                                    </span>
                                </td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        ` : '<div class="empty">No marks available.</div>';

 } catch (error) {
  toast(error.message);
 }
}

async function resultPage() {
 page('Results', `
        <div class="page-heading">
            <div>
                <h2>Student Results</h2>
                <p>View overall or semester-wise academic performance.</p>
            </div>
        </div>

        <div class="panel">
            <div class="toolbar">

                <select id="resultStudent" class="select">
                    ${options(students, student =>
     student.name + ' — ' + student.rollNumber)}
                </select>

                <select id="resultSemester" class="select">
                    <option value="">Overall Result</option>
                    ${options(semesters, semester =>
     semester.semesterName ||
     ('Semester ' + semester.semesterNumber))}
                </select>

                <button class="btn btn-primary" onclick="loadResult()">
                    View Result
                </button>

            </div>

            <div id="resultOutput" class="muted">
                Select a student and click View Result.
            </div>
        </div>
    `);
}

async function loadResult() {
 const id = $('#resultStudent').value;
 const semester = $('#resultSemester').value;

 try {
  const data = await request(
      '/api/results/student/' + id +
      (semester ? '/semester/' + semester : '')
  );

  const percentage =
      data.overallPercentage ?? data.percentage ?? 0;

  const status =
      data.overallResult ?? data.resultStatus ?? data.status ?? '—';

  const subjectResults = data.subjectResults || [];

  $('#resultOutput').innerHTML = `
            <div class="stats">

                <div class="result-box">
                    <div class="stat-label">Student</div>
                    <b>${esc(data.studentName || data.name || 'Student')}</b>
                </div>

                <div class="result-box">
                    <div class="stat-label">Percentage</div>
                    <strong>${esc(percentage)}%</strong>
                </div>

                <div class="result-box">
                    <div class="stat-label">CGPA</div>
                    <strong>${esc(data.cgpa ?? '—')}</strong>
                </div>

                <div class="result-box">
                    <div class="stat-label">Status</div>
                    <strong>${esc(status)}</strong>
                </div>

            </div>

            <div class="panel">
                <h3>Academic Performance</h3>

                <p>
                    Total Marks:
                    <b>
                        ${esc(data.totalMarks ?? '—')} /
                        ${esc(data.totalMaxMarks ?? '—')}
                    </b>
                </p>

                <p>
                    Overall Percentage:
                    <b>${esc(percentage)}%</b>
                </p>
            </div>

            <div class="panel">
                <h3>Subject-wise Results</h3>

                ${subjectResults.length ? `
                    <div class="table-wrap">
                        <table>
                            <thead>
                                <tr>
                                    <th>Subject</th>
                                    <th>Code</th>
                                    <th>Credits</th>
                                    <th>Marks</th>
                                    <th>Percentage</th>
                                    <th>Grade</th>
                                    <th>Grade Point</th>
                                    <th>Result</th>
                                </tr>
                            </thead>

                            <tbody>
                                ${subjectResults.map(subject => `
                                    <tr>
                                        <td>${esc(subject.subjectName)}</td>
                                        <td>${esc(subject.subjectCode)}</td>
                                        <td>${esc(subject.credits)}</td>
                                        <td>
                                            ${esc(subject.marksObtained)} /
                                            ${esc(subject.maxMarks)}
                                        </td>
                                        <td>${esc(subject.percentage)}%</td>
                                        <td><b>${esc(subject.grade)}</b></td>
                                        <td>${esc(subject.gradePoint)}</td>
                                        <td>${esc(subject.result)}</td>
                                    </tr>
                                `).join('')}
                            </tbody>
                        </table>
                    </div>
                ` : '<div class="empty">No subject results available.</div>'}
            </div>
        `;

 } catch (error) {
  toast(error.message);
 }
}

async function rankingsPage() {
 page('Rankings', `
        <div class="page-heading">
            <div>
                <h2>Student Rankings</h2>
                <p>Compare student academic performance.</p>
            </div>
        </div>

        <div class="panel">
            <div class="toolbar">

                <select id="rankSemester" class="select">
                    <option value="">Overall Ranking</option>
                    ${options(semesters, semester =>
     semester.semesterName ||
     ('Semester ' + semester.semesterNumber))}
                </select>

                <button class="btn btn-primary" onclick="loadRankings()">
                    Show Rankings
                </button>

            </div>

            <div id="rankOutput" class="muted">
                Choose a semester or show overall ranking.
            </div>
        </div>
    `);
}

async function loadRankings() {
 const semester = $('#rankSemester').value;

 try {
  const data = await request(
      '/api/rankings' +
      (semester ? '/semester/' + semester : '')
  );

  const rows = arr(data);

  $('#rankOutput').innerHTML = rows.length ? `
            <div class="table-wrap">
                <table>
                    <thead>
                        <tr>
                            <th>Rank</th>
                            <th>Student</th>
                            <th>Percentage</th>
                            <th>CGPA</th>
                        </tr>
                    </thead>

                    <tbody>
                        ${rows.map((record, index) => `
                            <tr>
                                <td>
                                    <span class="pill">
                                        #${esc(record.rank ?? index + 1)}
                                    </span>
                                </td>

                                <td>
                                    ${esc(record.studentName || record.name)}
                                </td>

                                <td>${esc(record.percentage)}%</td>

                                <td>${esc(record.cgpa)}</td>
                            </tr>
                        `).join('')}
                    </tbody>
                </table>
            </div>
        ` : '<div class="empty">No ranking records available.</div>';

 } catch (error) {
  toast(error.message);
 }
}

async function refresh() {
 await render();
}

async function render() {
 try {
  await loadBase();

  if (currentPage === 'dashboard') {
   dashboard();

  } else if (configs[currentPage]) {
   listPage(
       currentPage,
       { students, subjects, semesters }[currentPage]
   );

  } else if (currentPage === 'marks') {
   await marksPage();

  } else if (currentPage === 'results') {
   await resultPage();

  } else if (currentPage === 'rankings') {
   await rankingsPage();
  }

 } catch (error) {
  page('Connection Error', `
            <div class="panel">
                <h3>Backend connection failed</h3>

                <p class="muted">${esc(error.message)}</p>

                <p>
                    Make sure Spring Boot is running on port 8080
                    and open this page at https://studentgradertrackerweb.onrender.com.
                </p>

                <button class="btn btn-primary" onclick="render()">
                    Retry
                </button>
            </div>
        `);
 }
}

function go(pageName) {
 currentPage = pageName;
 render();
}

document.querySelectorAll('.nav-link').forEach(button => {
 button.addEventListener('click', () => {
  go(button.dataset.page);
 });
});

render();
