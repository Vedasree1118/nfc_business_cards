/**
 * Custom JavaScript for Digital Business Card Application
 */

document.addEventListener('DOMContentLoaded', function () {
  // Initialize tooltips
  initializeTooltips();

  // Add loading states to buttons
  addButtonLoadingStates();

  // Initialize form validations
  initializeFormValidations();

  // Add copy to clipboard functionality
  initializeCopyToClipboard();

  // Initialize analytics charts
  initializeAnalyticsCharts();

  // Add smooth scrolling
  initializeSmoothScrolling();
});

/**
 * Initialize Bootstrap tooltips
 */
function initializeTooltips() {
  var tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
  var tooltipList = tooltipTriggerList.map(function (tooltipTriggerEl) {
    return new bootstrap.Tooltip(tooltipTriggerEl);
  });
}

/**
 * Add loading states to form submission buttons
 */
function addButtonLoadingStates() {
  const forms = document.querySelectorAll('form');

  forms.forEach(form => {
    form.addEventListener('submit', function (e) {
      const submitBtn = form.querySelector('button[type="submit"]');
      if (submitBtn) {
        submitBtn.classList.add('btn-loading');
        submitBtn.disabled = true;

        // Re-enable button after 5 seconds as fallback
        setTimeout(() => {
          submitBtn.classList.remove('btn-loading');
          submitBtn.disabled = false;
        }, 5000);
      }
    });
  });
}

/**
 * Initialize form validations
 */
function initializeFormValidations() {
  // Password confirmation validation
  const passwordField = document.getElementById('password');
  const confirmPasswordField = document.getElementById('confirmPassword');

  if (passwordField && confirmPasswordField) {
    confirmPasswordField.addEventListener('input', function () {
      if (passwordField.value !== confirmPasswordField.value) {
        confirmPasswordField.setCustomValidity('Passwords do not match');
      } else {
        confirmPasswordField.setCustomValidity('');
      }
    });
  }

  // URL validation for social links
  const urlFields = document.querySelectorAll('input[type="url"]');
  urlFields.forEach(field => {
    field.addEventListener('blur', function () {
      if (this.value && !isValidUrl(this.value)) {
        this.setCustomValidity('Please enter a valid URL');
      } else {
        this.setCustomValidity('');
      }
    });
  });
}

/**
 * Validate URL format
 */
function isValidUrl(string) {
  try {
    new URL(string);
    return true;
  } catch (_) {
    return false;
  }
}

/**
 * Initialize copy to clipboard functionality
 */
function initializeCopyToClipboard() {
  // Add copy buttons to profile URLs
  const profileLinks = document.querySelectorAll('.profile-url');

  profileLinks.forEach(link => {
    const copyBtn = document.createElement('button');
    copyBtn.className = 'btn btn-sm btn-outline-secondary ms-2';
    copyBtn.innerHTML = '<i class="bi bi-clipboard"></i>';
    copyBtn.onclick = function (e) {
      e.preventDefault();
      copyToClipboard(link.href);

      // Show feedback
      const originalContent = copyBtn.innerHTML;
      copyBtn.innerHTML = '<i class="bi bi-check"></i>';
      copyBtn.classList.remove('btn-outline-secondary');
      copyBtn.classList.add('btn-success');

      setTimeout(() => {
        copyBtn.innerHTML = originalContent;
        copyBtn.classList.remove('btn-success');
        copyBtn.classList.add('btn-outline-secondary');
      }, 2000);
    };

    link.parentNode.appendChild(copyBtn);
  });
}

/**
 * Copy text to clipboard
 */
function copyToClipboard(text) {
  if (navigator.clipboard) {
    navigator.clipboard.writeText(text);
  } else {
    // Fallback for older browsers
    const textArea = document.createElement('textarea');
    textArea.value = text;
    document.body.appendChild(textArea);
    textArea.focus();
    textArea.select();
    document.execCommand('copy');
    document.body.removeChild(textArea);
  }
}

/**
 * Initialize analytics charts
 */
function initializeAnalyticsCharts() {
  // This is handled in the analytics.html template
  // Additional chart configurations can be added here
}

/**
 * Add smooth scrolling to anchor links
 */
function initializeSmoothScrolling() {
  const anchors = document.querySelectorAll('a[href^="#"]');

  anchors.forEach(anchor => {
    anchor.addEventListener('click', function (e) {
      e.preventDefault();
      const target = document.querySelector(this.getAttribute('href'));

      if (target) {
        target.scrollIntoView({
          behavior: 'smooth',
          block: 'start'
        });
      }
    });
  });
}

/**
 * Show notification toast
 */
function showToast(message, type = 'info') {
  const toastContainer = getOrCreateToastContainer();

  const toast = document.createElement('div');
  toast.className = `toast align-items-center text-white bg-${type} border-0`;
  toast.setAttribute('role', 'alert');
  toast.innerHTML = `
        <div class="d-flex">
            <div class="toast-body">
                ${message}
            </div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
        </div>
    `;

  toastContainer.appendChild(toast);

  const bsToast = new bootstrap.Toast(toast);
  bsToast.show();

  // Remove from DOM after hiding
  toast.addEventListener('hidden.bs.toast', function () {
    toast.remove();
  });
}

/**
 * Get or create toast container
 */
function getOrCreateToastContainer() {
  let container = document.querySelector('.toast-container');

  if (!container) {
    container = document.createElement('div');
    container.className = 'toast-container position-fixed bottom-0 end-0 p-3';
    document.body.appendChild(container);
  }

  return container;
}

/**
 * Confirm dialog for delete actions
 */
function confirmDelete(message = 'Are you sure you want to delete this item?') {
  return confirm(message);
}

/**
 * Handle QR code download
 */
function downloadQRCode(profileId, context = '') {
  const url = `/dashboard/qr/${profileId}${context ? `?context=${context}` : ''}`;

  // Create temporary link and trigger download
  const link = document.createElement('a');
  link.href = url;
  link.download = `profile-${profileId}-qr.png`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
}

/**
 * Handle PDF download
 */
function downloadPDF(profileId) {
  const url = `/dashboard/pdf/${profileId}`;

  // Create temporary link and trigger download
  const link = document.createElement('a');
  link.href = url;
  link.download = `profile-${profileId}-resume.pdf`;
  document.body.appendChild(link);
  link.click();
  document.body.removeChild(link);
}

/**
 * Initialize profile share functionality
 */
function initializeProfileShare() {
  const shareButtons = document.querySelectorAll('.share-profile');

  shareButtons.forEach(button => {
    button.addEventListener('click', function (e) {
      e.preventDefault();
      const profileUrl = this.dataset.url;
      const profileName = this.dataset.name;

      if (navigator.share) {
        navigator.share({
          title: `${profileName} - Digital Business Card`,
          text: `Check out ${profileName}'s digital business card`,
          url: profileUrl
        });
      } else {
        copyToClipboard(profileUrl);
        showToast('Profile URL copied to clipboard!', 'success');
      }
    });
  });
}

/**
 * Format phone number
 */
function formatPhoneNumber(input) {
  const phoneNumber = input.value.replace(/\D/g, '');
  const phoneNumberLength = phoneNumber.length;

  if (phoneNumberLength < 4) {
    input.value = phoneNumber;
  } else if (phoneNumberLength < 7) {
    input.value = `(${phoneNumber.slice(0, 3)}) ${phoneNumber.slice(3)}`;
  } else {
    input.value = `(${phoneNumber.slice(0, 3)}) ${phoneNumber.slice(3, 6)}-${phoneNumber.slice(6, 10)}`;
  }
}

// Initialize on page load
document.addEventListener('DOMContentLoaded', function () {
  initializeProfileShare();

  // Phone number formatting
  const phoneInputs = document.querySelectorAll('input[type="tel"]');
  phoneInputs.forEach(input => {
    input.addEventListener('input', function () {
      formatPhoneNumber(this);
    });
  });
});