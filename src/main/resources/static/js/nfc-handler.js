/**
 * NFC Tag Writing and Reading Handler
 */

let selectedProfile = null;
let selectedContext = '';

// Check NFC availability on page load
document.addEventListener('DOMContentLoaded', function () {
  checkNFCSupport();
  initializeEventListeners();
});

/**
 * Check if NFC is supported
 */
async function checkNFCSupport() {
  const browserCheck = document.getElementById('browserCheck');

  if ('NDEFReader' in window) {
    try {
      const permission = await navigator.permissions.query({ name: "nfc" });

      if (permission.state === "granted") {
        browserCheck.className = 'alert alert-success';
        browserCheck.innerHTML = '<i class="bi bi-check-circle"></i> NFC is supported and enabled!';
      } else if (permission.state === "prompt") {
        browserCheck.className = 'alert alert-info';
        browserCheck.innerHTML = '<i class="bi bi-info-circle"></i> NFC is supported. Permission will be requested when writing.';
      } else {
        browserCheck.className = 'alert alert-warning';
        browserCheck.innerHTML = '<i class="bi bi-exclamation-triangle"></i> NFC permission denied. Please enable NFC in browser settings.';
      }
    } catch (error) {
      browserCheck.className = 'alert alert-success';
      browserCheck.innerHTML = '<i class="bi bi-check-circle"></i> NFC is supported!';
    }
  } else {
    browserCheck.className = 'alert alert-danger';
    browserCheck.innerHTML = `
      <i class="bi bi-x-circle"></i> NFC is not supported in your browser.
      <br><small>NFC writing requires Chrome on Android. For iOS, use the "Shortcuts" app or third-party NFC apps.</small>
    `;
    document.getElementById('writeNFCBtn').disabled = true;
    document.getElementById('readNFCBtn').disabled = true;
  }
}

/**
 * Initialize event listeners
 */
function initializeEventListeners() {
  const profileSelect = document.getElementById('profileSelect');
  const contextSelect = document.getElementById('contextSelect');
  const writeNFCBtn = document.getElementById('writeNFCBtn');
  const readNFCBtn = document.getElementById('readNFCBtn');

  profileSelect.addEventListener('change', handleProfileSelection);
  contextSelect.addEventListener('change', handleContextChange);

  if (writeNFCBtn) {
    writeNFCBtn.addEventListener('click', writeNFCTag);
  }

  if (readNFCBtn) {
    readNFCBtn.addEventListener('click', readNFCTag);
  }
}

/**
 * Handle profile selection
 */
async function handleProfileSelection(event) {
  const profileId = event.target.value;
  const writeInstructions = document.getElementById('writeInstructions');
  const writeSection = document.getElementById('writeSection');
  const profilePreview = document.getElementById('profilePreview');

  if (!profileId) {
    writeInstructions.classList.remove('d-none');
    writeSection.classList.add('d-none');
    profilePreview.classList.add('d-none');
    selectedProfile = null;
    return;
  }

  selectedProfile = profileId;
  selectedContext = document.getElementById('contextSelect').value;

  // Generate preview
  try {
    const response = await fetch('/nfc/generate-tag-data', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      body: `profileId=${profileId}&context=${selectedContext}`
    });

    const data = await response.json();

    document.getElementById('previewUrl').textContent = data.url;
    document.getElementById('previewName').textContent = data.profileName;
    document.getElementById('previewContext').textContent = data.context;

    writeInstructions.classList.add('d-none');
    writeSection.classList.remove('d-none');
    profilePreview.classList.remove('d-none');

  } catch (error) {
    console.error('Error generating preview:', error);
    alert('Error loading profile data');
  }
}

/**
 * Handle context change
 */
function handleContextChange() {
  if (selectedProfile) {
    handleProfileSelection({ target: { value: selectedProfile } });
  }
}

/**
 * Write data to NFC tag
 */
async function writeNFCTag() {
  const writeStatus = document.getElementById('writeStatus');
  const writeBtn = document.getElementById('writeNFCBtn');

  if (!selectedProfile) {
    showStatus(writeStatus, 'danger', 'Please select a profile first');
    return;
  }

  try {
    writeBtn.disabled = true;
    showStatus(writeStatus, 'info', '<i class="spinner-border spinner-border-sm"></i> Initializing NFC...');

    const ndef = new NDEFReader();
    await ndef.write({
      records: [{
        recordType: "url",
        data: document.getElementById('previewUrl').textContent
      }]
    });

    showStatus(writeStatus, 'success', '<i class="bi bi-check-circle"></i> NFC tag written successfully! You can now test it.');

    // Vibrate on success (if supported)
    if ('vibrate' in navigator) {
      navigator.vibrate(200);
    }

  } catch (error) {
    console.error('NFC write error:', error);
    let errorMessage = 'Failed to write NFC tag';

    if (error.name === 'NotAllowedError') {
      errorMessage = 'NFC permission denied. Please grant permission and try again.';
    } else if (error.name === 'NotSupportedError') {
      errorMessage = 'NFC is not supported on this device.';
    } else if (error.name === 'NotReadableError') {
      errorMessage = 'Cannot write to this NFC tag. It may be locked or incompatible.';
    }

    showStatus(writeStatus, 'danger', `<i class="bi bi-x-circle"></i> ${errorMessage}`);
  } finally {
    writeBtn.disabled = false;
  }
}

/**
 * Read NFC tag
 */
async function readNFCTag() {
  const readStatus = document.getElementById('readStatus');
  const readBtn = document.getElementById('readNFCBtn');

  try {
    readBtn.disabled = true;
    showStatus(readStatus, 'info', '<i class="spinner-border spinner-border-sm"></i> Hold NFC tag near device...');

    const ndef = new NDEFReader();
    await ndef.scan();

    ndef.addEventListener("reading", ({ message, serialNumber }) => {
      console.log(`NFC tag read - Serial: ${serialNumber}`);

      for (const record of message.records) {
        if (record.recordType === "url") {
          const decoder = new TextDecoder(record.encoding);
          const url = decoder.decode(record.data);

          // Verify the URL
          verifyNFCTag(url, readStatus);
          break;
        }
      }
    });

  } catch (error) {
    console.error('NFC read error:', error);
    showStatus(readStatus, 'danger', `<i class="bi bi-x-circle"></i> Failed to read NFC tag: ${error.message}`);
  } finally {
    readBtn.disabled = false;
  }
}

/**
 * Verify NFC tag URL
 */
async function verifyNFCTag(url, statusElement) {
  try {
    const response = await fetch('/nfc/verify-tag', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      body: `url=${encodeURIComponent(url)}`
    });

    const data = await response.json();

    if (data.valid) {
      showStatus(statusElement, 'success', `
        <i class="bi bi-check-circle"></i> <strong>Valid NFC Tag!</strong><br>
        Profile: ${data.profileName}<br>
        Email: ${data.profileEmail}<br>
        URL: ${url}
      `);
    } else {
      showStatus(statusElement, 'warning', `
        <i class="bi bi-exclamation-triangle"></i> ${data.message}
      `);
    }
  } catch (error) {
    showStatus(statusElement, 'danger', `<i class="bi bi-x-circle"></i> Error verifying tag`);
  }
}

/**
 * Show status message
 */
function showStatus(element, type, message) {
  element.className = `alert alert-${type}`;
  element.innerHTML = message;
  element.classList.remove('d-none');
}