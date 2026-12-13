const form = document.getElementById("empForm");
const tbody = document.getElementById("tbody");
const searchBox = document.getElementById("search");
const msg = document.getElementById("msg");
const formTitle = document.getElementById("formTitle");
const saveBtn = document.getElementById("saveBtn");
const cancelBtn = document.getElementById("cancelBtn");

let editingId = null; // null = adding, a number = editing that employee

function showMessage(text, ok = true) {
  msg.textContent = text;
  msg.className = ok ? "msg ok" : "msg err";
  setTimeout(() => (msg.textContent = ""), 3500);
}

function makeButton(label, cssClass, onClick) {
  const b = document.createElement("button");
  b.textContent = label;
  b.className = cssClass;
  b.addEventListener("click", onClick);
  return b;
}

async function loadEmployees() {
  try {
    const res = await fetch("/api/employees?search=" + encodeURIComponent(searchBox.value.trim()));
    const list = await res.json();
    tbody.innerHTML = "";

    if (list.length === 0) {
      tbody.innerHTML = '<tr><td colspan="8" class="empty">No employees found</td></tr>';
      return;
    }

    list.forEach((emp) => {
      const tr = document.createElement("tr");
      [emp.id, emp.name, emp.email, emp.phone, emp.department, emp.designation, emp.salary].forEach((v) => {
        const td = document.createElement("td");
        td.textContent = v; // textContent (not innerHTML) keeps the page safe from injected HTML
        tr.appendChild(td);
      });

      const actions = document.createElement("td");
      actions.appendChild(makeButton("Edit", "btn small", () => startEdit(emp)));
      actions.appendChild(makeButton("Delete", "btn small danger", () => removeEmployee(emp)));
      tr.appendChild(actions);
      tbody.appendChild(tr);
    });
  } catch (err) {
    showMessage("Could not load employees. Is the server running?", false);
  }
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  const body = new URLSearchParams(new FormData(form));
  const url = editingId ? "/api/employees?id=" + editingId : "/api/employees";

  try {
    const res = await fetch(url, {
      method: editingId ? "PUT" : "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body,
    });
    const data = await res.json();
    if (!res.ok) return showMessage(data.error, false);

    showMessage(data.message);
    resetForm();
    loadEmployees();
  } catch (err) {
    showMessage("Server not reachable", false);
  }
});

function startEdit(emp) {
  editingId = emp.id;
  for (const field of ["name", "email", "phone", "department", "designation", "salary"]) {
    form.elements[field].value = emp[field];
  }
  formTitle.textContent = "Edit Employee #" + emp.id;
  saveBtn.textContent = "Update Employee";
  cancelBtn.hidden = false;
  window.scrollTo({ top: 0, behavior: "smooth" });
}

function resetForm() {
  editingId = null;
  form.reset();
  formTitle.textContent = "Add Employee";
  saveBtn.textContent = "Save Employee";
  cancelBtn.hidden = true;
}
cancelBtn.addEventListener("click", resetForm);

async function removeEmployee(emp) {
  if (!confirm("Delete " + emp.name + "?")) return;
  const res = await fetch("/api/employees?id=" + emp.id, { method: "DELETE" });
  const data = await res.json();
  showMessage(data.message || data.error, res.ok);
  if (editingId === emp.id) resetForm();
  loadEmployees();
}

// search as you type (waits 300 ms after the last key press)
let timer;
searchBox.addEventListener("input", () => {
  clearTimeout(timer);
  timer = setTimeout(loadEmployees, 300);
});

loadEmployees();
