document.addEventListener('click', function (e) {
  var el = e.target.closest('[data-confirm]');
  if (el && !confirm(el.getAttribute('data-confirm'))) e.preventDefault();
});
document.querySelectorAll('input[data-filter]').forEach(function (inp) {
  inp.addEventListener('input', function () {
    var q = inp.value.toLowerCase();
    document.querySelectorAll(inp.getAttribute('data-filter') + ' tbody tr').forEach(function (r) {
      r.style.display = r.textContent.toLowerCase().indexOf(q) >= 0 ? '' : 'none';
    });
  });
});
var all = document.getElementById('checkAll');
if (all) all.addEventListener('change', function () {
  document.querySelectorAll('input.present').forEach(function (c) { c.checked = all.checked; });
});
