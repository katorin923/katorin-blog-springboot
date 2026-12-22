(() => {
  function initDeleteConfirmForms() {
    const forms = document.querySelectorAll(".admin-delete-form");
    forms.forEach((form) => {
      form.addEventListener("submit", (event) => {
        const needPassword = form.dataset.requiresPassword === "true";
        if (!needPassword) {
          if (!window.confirm("确定要删除这条记录吗？")) {
            event.preventDefault();
          }
          return;
        }

        if (!window.confirm("删除后不可恢复，确认继续吗？")) {
          event.preventDefault();
          return;
        }

        const password = window.prompt("请输入管理员密码确认删除：");
        if (!password) {
          event.preventDefault();
          return;
        }

        const hiddenInput = form.querySelector("input[name='confirmPassword']");
        if (!hiddenInput) {
          event.preventDefault();
          return;
        }
        hiddenInput.value = password;
      });
    });
  }

  function initImagePreview() {
    const fileInputs = document.querySelectorAll("input[type='file'][data-preview-target]");
    fileInputs.forEach((input) => {
      input.addEventListener("change", () => {
        const previewId = input.dataset.previewTarget;
        const preview = previewId ? document.getElementById(previewId) : null;
        const file = input.files && input.files[0];
        if (!preview || !file) {
          return;
        }
        const objectUrl = URL.createObjectURL(file);
        preview.src = objectUrl;
        preview.onload = () => URL.revokeObjectURL(objectUrl);
      });
    });
  }

  function run() {
    initDeleteConfirmForms();
    initImagePreview();
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", run);
  } else {
    run();
  }
})();
