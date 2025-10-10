/**
 * NFC Integration JavaScript
 */
class NFCManager {
  constructor() {
    this.nfcSupported = 'NDEFReader' in window;
    this.reader = null;
    this.writer = null;
    console.log('NFCManager initialized. NFC supported:', this.nfcSupported);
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
      console.log('NFC not supported, showing manual instructions');
      this.showManualInstructions(profileId, context);
      return;
    }

    try {
      const url = `/api/nfc/generate-url/${profileId}${context ? '?context=' + context : ''}`;
      console.log('Fetching NFC data from:', url);

      const response = await fetch(url);
      if (!response.ok) {
        throw new Error('Failed to generate NFC URL');
      }

      const data = await response.json();
      const nfcUrl = data.url;

      console.log('Writing NFC URL:', nfcUrl);

      if (!this.writer) {
        await this.requestPermission();
      }

      await this.writer.write({
        records: [{ recordType: 'url', data: nfcUrl }]
      });

      alert(`✅ NFC Tag Written!\n\nProfile: ${data.profileName}\nURL: ${nfcUrl}`);
      console.log('NFC tag written successfully');
    } catch (error) {
      console.error('Failed to write NFC tag:', error);

      if (error.name === 'NotAllowedError') {
        alert('❌ Permission denied. Please allow NFC access.');
      } else if (error.name === 'NotSupportedError') {
        this.showManualInstructions(profileId, context);
      } else {
        alert('❌ Failed to write NFC tag: ' + error.message);
      }
    }
  }

  async showManualInstructions(profileId, context) {
    try {
      const url = `/api/nfc/write-instructions/${profileId}${context ? '?context=' + context : ''}`;
      const response = await fetch(url);

      if (!response.ok) {
        throw new Error('Failed to get instructions');
      }

      const data = await response.json();

      const modalHtml = `
                <div class="modal fade" id="nfcInstructionsModal" tabindex="-1">
                    <div class="modal-dialog modal-lg">
                        <div class="modal-content">
                            <div class="modal-header bg-primary text-white">
                                <h5 class="modal-title">📱 NFC Tag Write Instructions</h5>
                                <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                            </div>
                            <div class="modal-body">
                                <div class="alert alert-info">
                                    <i class="bi bi-info-circle"></i> Web NFC not supported. Use an NFC writing app.
                                </div>
                                <pre class="bg-light p-3 rounded" style="white-space: pre-wrap;">${data.instructions}</pre>
                                <div class="mt-3">
                                    <label class="form-label fw-bold">URL to write:</label>
                                    <div class="input-group">
                                        <input type="text" class="form-control" value="${data.url}" id="nfc-url-copy" readonly>
                                        <button class="btn btn-outline-secondary" type="button" id="copyUrlBtn">
                                            <i class="bi bi-clipboard"></i> Copy
                                        </button>
                                    </div>
                                </div>
                            </div>
                            <div class="modal-footer">
                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                            </div>
                        </div>
                    </div>
                </div>
            `;

      const existingModal = document.getElementById('nfcInstructionsModal');
      if (existingModal) existingModal.remove();

      document.body.insertAdjacentHTML('beforeend', modalHtml);

      const modalElement = document.getElementById('nfcInstructionsModal');
      const modal = new bootstrap.Modal(modalElement);
      modal.show();

      document.getElementById('copyUrlBtn').addEventListener('click', function () {
        const input = document.getElementById('nfc-url-copy');
        input.select();
        navigator.clipboard.writeText(input.value);
        this.innerHTML = '<i class="bi bi-check"></i> Copied!';
        setTimeout(() => {
          this.innerHTML = '<i class="bi bi-clipboard"></i> Copy';
        }, 2000);
      });

      modalElement.addEventListener('hidden.bs.modal', function () {
        modalElement.remove();
      });

    } catch (error) {
      console.error('Failed to show manual instructions:', error);
      alert('❌ Failed to load NFC instructions');
    }
  }
}

const nfcManager = new NFCManager();
window.nfcManager = nfcManager;

document.addEventListener('DOMContentLoaded', () => {
  if (nfcManager.isSupported()) {
    console.log('✅ NFC is supported');
  } else {
    console.warn('⚠️ NFC not supported - manual instructions will be shown');
  }
});

console.log('NFC Manager loaded successfully');