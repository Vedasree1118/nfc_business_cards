/**
 * NFC Integration JavaScript - Enhanced Version
 */
class NFCManager {
  constructor() {
    this.nfcSupported = 'NDEFReader' in window;
    this.reader = null;
    this.writer = null;
    this.isAndroid = /android/i.test(navigator.userAgent);
    this.isIOS = /iPad|iPhone|iPod/.test(navigator.userAgent);

    console.log('NFCManager initialized:', {
      nfcSupported: this.nfcSupported,
      platform: this.isAndroid ? 'Android' : this.isIOS ? 'iOS' : 'Desktop',
      userAgent: navigator.userAgent
    });
  }

  isSupported() {
    return this.nfcSupported;
  }

  async requestPermission() {
    if (!this.nfcSupported) {
      throw new Error('NFC is not supported on this device/browser');
    }
    try {
      this.reader = new NDEFReader();
      this.writer = new NDEFReader();
      return true;
    } catch (error) {
      console.error('NFC permission error:', error);
      throw error;
    }
  }

  async writeTag(profileId, context = null) {
    console.log('writeTag called with profileId:', profileId);

    if (!this.nfcSupported) {
      this.showManualInstructions(profileId, context);
      return;
    }

    try {
      // ✅ Fetch URL WITHOUT context parameter
      const url = `/api/nfc/generate-url/${profileId}`;
      console.log('Fetching NFC data from:', url);

      const response = await fetch(url);
      if (!response.ok) {
        throw new Error('Failed to generate NFC URL');
      }

      const data = await response.json();
      const nfcUrl = data.url; // This will be /profile/{id} without context

      console.log('Writing NFC URL:', nfcUrl);

      if (!this.writer) {
        await this.requestPermission();
      }

      await this.writer.write({
        records: [{ recordType: 'url', data: nfcUrl }]
      });

      this.showSuccessNotification(data.profileName, nfcUrl);
      console.log('✅ NFC tag written successfully');

    } catch (error) {
      console.error('Failed to write NFC tag:', error);

      if (error.name === 'NotAllowedError') {
        this.showErrorNotification('Permission denied. Please allow NFC access in your browser settings.');
      } else if (error.name === 'NotSupportedError') {
        this.showManualInstructions(profileId, context);
      } else if (error.name === 'NotReadableError') {
        this.showErrorNotification('Cannot write to this NFC tag. It may be locked or read-only.');
      } else {
        this.showErrorNotification('Failed to write NFC tag: ' + error.message);
      }
    }
  }

  showSuccessNotification(profileName, url) {
    const notification = document.createElement('div');
    notification.className = 'alert alert-success alert-dismissible fade show position-fixed top-0 start-50 translate-middle-x mt-3';
    notification.style.zIndex = '9999';
    notification.innerHTML = `
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      <h5 class="alert-heading"><i class="bi bi-check-circle"></i> NFC Tag Written Successfully!</h5>
      <p class="mb-1"><strong>Profile:</strong> ${profileName}</p>
      <p class="mb-0 small">You can now tap this tag with any NFC-enabled device.</p>
    `;
    document.body.appendChild(notification);

    setTimeout(() => {
      notification.remove();
    }, 5000);
  }

  showErrorNotification(message) {
    const notification = document.createElement('div');
    notification.className = 'alert alert-danger alert-dismissible fade show position-fixed top-0 start-50 translate-middle-x mt-3';
    notification.style.zIndex = '9999';
    notification.innerHTML = `
      <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
      <h5 class="alert-heading"><i class="bi bi-x-circle"></i> Error</h5>
      <p class="mb-0">${message}</p>
    `;
    document.body.appendChild(notification);

    setTimeout(() => {
      notification.remove();
    }, 5000);
  }

  async showManualInstructions(profileId, context) {
    try {
      const url = `/api/nfc/write-instructions/${profileId}${context ? '?context=' + context : ''}`;
      const response = await fetch(url);

      if (!response.ok) {
        throw new Error('Failed to get instructions');
      }

      const data = await response.json();

      // Determine platform-specific message
      let platformMessage = '';
      if (this.isAndroid) {
        platformMessage = `
          <div class="alert alert-success">
            <i class="bi bi-android2"></i> <strong>Android Detected!</strong>
            <p class="mb-0 small">You can use Chrome's Web NFC on supported Android devices. Make sure NFC is enabled in Settings.</p>
          </div>
        `;
      } else if (this.isIOS) {
        platformMessage = `
          <div class="alert alert-info">
            <i class="bi bi-apple"></i> <strong>iOS Detected!</strong>
            <p class="mb-0 small">iOS doesn't support Web NFC. Please use the apps listed below to write your NFC tag.</p>
          </div>
        `;
      } else {
        platformMessage = `
          <div class="alert alert-warning">
            <i class="bi bi-laptop"></i> <strong>Desktop Browser Detected!</strong>
            <p class="mb-0 small">NFC is only available on mobile devices. Use your phone to write the tag.</p>
          </div>
        `;
      }

      const modalHtml = `
        <div class="modal fade" id="nfcInstructionsModal" tabindex="-1" aria-labelledby="nfcModalLabel" aria-hidden="true">
          <div class="modal-dialog modal-lg modal-dialog-scrollable">
            <div class="modal-content">
              <div class="modal-header bg-primary text-white">
                <h5 class="modal-title" id="nfcModalLabel">
                  <i class="bi bi-broadcast"></i> NFC Tag Write Instructions
                </h5>
                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
              </div>
              <div class="modal-body">
                ${platformMessage}

                <div class="alert alert-info">
                  <i class="bi bi-info-circle"></i> <strong>Web NFC Not Available</strong>
                  <p class="mb-0">Your current browser/device doesn't support Web NFC. Follow the instructions below to write your NFC tag manually.</p>
                </div>

                <h6 class="mt-4"><i class="bi bi-1-circle text-primary"></i> Copy Your Profile URL</h6>
                <div class="input-group mb-3">
                  <input type="text" class="form-control" value="${data.url}" id="nfc-url-copy" readonly>
                  <button class="btn btn-primary" type="button" id="copyUrlBtn" aria-label="Copy URL">
                    <i class="bi bi-clipboard"></i> Copy
                  </button>
                </div>

                <h6 class="mt-4"><i class="bi bi-2-circle text-primary"></i> Download an NFC Writing App</h6>
                <div class="row g-2 mb-3">
                  <div class="col-md-6">
                    <div class="card h-100">
                      <div class="card-body">
                        <h6><i class="bi bi-android2 text-success"></i> Android</h6>
                        <ul class="small mb-0">
                          <li><strong>NFC Tools</strong> (Recommended)</li>
                          <li>TagWriter by NXP</li>
                          <li>NFC Task Launcher</li>
                        </ul>
                      </div>
                    </div>
                  </div>
                  <div class="col-md-6">
                    <div class="card h-100">
                      <div class="card-body">
                        <h6><i class="bi bi-apple"></i> iOS</h6>
                        <ul class="small mb-0">
                          <li><strong>NFC Tools</strong> (iOS 13+)</li>
                          <li>Shortcuts App (built-in)</li>
                          <li>GoToTags</li>
                        </ul>
                      </div>
                    </div>
                  </div>
                </div>

                <h6 class="mt-4"><i class="bi bi-3-circle text-primary"></i> Write the URL</h6>
                <pre class="bg-light p-3 rounded" style="white-space: pre-wrap;">${data.instructions}</pre>

                <div class="alert alert-success mt-3">
                  <h6><i class="bi bi-lightbulb"></i> Pro Tips:</h6>
                  <ul class="mb-0 small">
                    <li>Use NTAG215 or NTAG216 NFC tags for best compatibility</li>
                    <li>Make sure NFC is enabled in your phone's settings</li>
                    <li>Hold your phone's NFC antenna near the center of the tag</li>
                    <li>Wait for the confirmation beep/vibration</li>
                  </ul>
                </div>
              </div>
              <div class="modal-footer">
                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                <a href="${data.url}" target="_blank" class="btn btn-primary">
                  <i class="bi bi-box-arrow-up-right"></i> Open Profile URL
                </a>
              </div>
            </div>
          </div>
        </div>
      `;

      // Remove existing modal if any
      const existingModal = document.getElementById('nfcInstructionsModal');
      if (existingModal) {
        const existingInstance = bootstrap.Modal.getInstance(existingModal);
        if (existingInstance) {
          existingInstance.dispose();
        }
        existingModal.remove();
      }

      // Add modal to body
      document.body.insertAdjacentHTML('beforeend', modalHtml);

      // Show modal
      const modalElement = document.getElementById('nfcInstructionsModal');
      const modal = new bootstrap.Modal(modalElement, {
        backdrop: true,
        keyboard: true,
        focus: true
      });
      modal.show();

      // Add copy button functionality
      document.getElementById('copyUrlBtn').addEventListener('click', function () {
        const input = document.getElementById('nfc-url-copy');
        input.select();
        input.setSelectionRange(0, 99999); // For mobile devices

        navigator.clipboard.writeText(input.value)
          .then(() => {
            const originalText = this.innerHTML;
            this.innerHTML = '<i class="bi bi-check"></i> Copied!';
            this.classList.remove('btn-primary');
            this.classList.add('btn-success');

            setTimeout(() => {
              this.innerHTML = originalText;
              this.classList.remove('btn-success');
              this.classList.add('btn-primary');
            }, 2000);
          })
          .catch(err => {
            console.error('Failed to copy:', err);
            // Fallback for older browsers
            document.execCommand('copy');
            alert('URL copied to clipboard!');
          });
      });

      // Clean up modal on hide
      modalElement.addEventListener('hidden.bs.modal', function () {
        const instance = bootstrap.Modal.getInstance(modalElement);
        if (instance) {
          instance.dispose();
        }
        modalElement.remove();
      });

    } catch (error) {
      console.error('Failed to show manual instructions:', error);
      this.showErrorNotification('Failed to load NFC instructions. Please try again.');
    }
  }
}

// Initialize and export
const nfcManager = new NFCManager();
window.nfcManager = nfcManager;

// Log status on page load
document.addEventListener('DOMContentLoaded', () => {
  if (nfcManager.isSupported()) {
    console.log('✅ NFC is supported on this device/browser');
  } else {
    console.warn('⚠️ NFC not supported - Manual instructions available');

    // Show info banner on dashboard if NFC not supported
    const nfcButtons = document.querySelectorAll('.nfc-write-btn');
    if (nfcButtons.length > 0) {
      const banner = document.createElement('div');
      banner.className = 'alert alert-info alert-dismissible fade show';
      banner.innerHTML = `
        <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        <h6><i class="bi bi-info-circle"></i> NFC Not Supported</h6>
        <p class="mb-0 small">Web NFC is not available on this device. Click the NFC button to see manual instructions for writing your tag.</p>
      `;

      const container = document.querySelector('.container.my-5');
      if (container) {
        container.insertBefore(banner, container.firstChild);
      }
    }
  }
});

console.log('NFC Manager loaded successfully');

