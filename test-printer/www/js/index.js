// Wait for the deviceready event before using any of Cordova's device APIs.
document.addEventListener('deviceready', onDeviceReady, false);

function onDeviceReady() {
    console.log('Running cordova-' + cordova.platformId + '@' + cordova.version);
    document.getElementById('deviceready').classList.add('ready');
    showStatus('Ready to test printer', 'success');
}

function getConfig() {
    const ip = document.getElementById('printerIP').value;
    const port = parseInt(document.getElementById('printerPort').value);
    return { ip, port };
}

function showStatus(message, type) {
    const statusDiv = document.getElementById('status');
    statusDiv.textContent = message;
    statusDiv.className = type || '';
    console.log('[' + type + '] ' + message);
}

async function testConnection() {
    const { ip, port } = getConfig();
    showStatus('Testing connection to ' + ip + ':' + port + '...', '');

    try {
        const result = await cordova.plugins.POSPrinter.testConnection(ip, port);
        showStatus('SUCCESS: ' + result, 'success');
    } catch (error) {
        showStatus('ERROR: ' + error, 'error');
    }
}

async function printText() {
    const { ip, port } = getConfig();
    showStatus('Printing text...', '');

    // TSPL commands for a simple label
    const tsplCommands =
        'SIZE 80 mm, 60 mm\n' +
        'GAP 3 mm, 0 mm\n' +
        'DIRECTION 1\n' +
        'CLS\n' +
        'TEXT 100,100,"3",0,1,1,"TEST PRINT"\n' +
        'TEXT 100,150,"2",0,1,1,"From Cordova Plugin"\n' +
        'BARCODE 100,200,"128",100,1,0,2,2,"12345678"\n' +
        'PRINT 1\n';

    try {
        const result = await cordova.plugins.POSPrinter.print(ip, port, tsplCommands);
        showStatus('SUCCESS: ' + result, 'success');
    } catch (error) {
        showStatus('ERROR: ' + error, 'error');
    }
}

async function printHTML() {
    const { ip, port } = getConfig();
    showStatus('Printing HTML content...', '');

    try {
        const result = await cordova.plugins.POSPrinter.printHTML(ip, port, 'printContent');
        showStatus('SUCCESS: ' + result, 'success');
    } catch (error) {
        showStatus('ERROR: ' + error, 'error');
    }
}
