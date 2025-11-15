# Cordova POS Printer Plugin

A flexible network printer plugin for Cordova applications that supports direct text printing and HTML content printing to TSPL-compatible thermal printers.

## Features

- **Direct TSPL Printing** - Send raw TSPL commands to thermal printers
- **HTML Content Printing** - Print HTML elements directly from your app
- **Connection Testing** - Verify printer connectivity before printing
- **Network Printing** - Direct TCP/IP socket communication (no drivers needed)
- **Promise-based API** - Modern async/await support
- **Input Validation** - Comprehensive error handling and validation
- **No Print Dialog** - Direct printing without user interaction
- **Android Support** - Works with Cordova Android 7.0.0+
- **5-Second Timeout** - Prevents hanging on unreachable printers
- **Resource Management** - Proper cleanup to prevent memory leaks

## Installation

### For Cordova Projects

```bash
cordova plugin add cordova-plugin-pos-printer
```

### For NPM/Node.js Projects

```bash
npm install cordova-plugin-pos-printer
```

## Usage

### Cordova Plugin API

The plugin is available through `cordova.plugins.POSPrinter`:

#### 1. Test Printer Connection

```javascript
async function checkPrinter() {
    try {
        const result = await cordova.plugins.POSPrinter.testConnection('192.168.1.210', 9100);
        console.log(result); // "Connection successful to 192.168.1.210:9100"
    } catch (error) {
        console.error('Connection failed:', error);
    }
}
```

#### 2. Print TSPL Commands

```javascript
async function printLabel() {
    const tsplCommands =
        'SIZE 80 mm, 60 mm\n' +
        'GAP 3 mm, 0 mm\n' +
        'DIRECTION 1\n' +
        'CLS\n' +
        'TEXT 100,100,"3",0,1,1,"HELLO WORLD"\n' +
        'BARCODE 100,200,"128",100,1,0,2,2,"12345678"\n' +
        'PRINT 1\n';

    try {
        const result = await cordova.plugins.POSPrinter.print('192.168.1.210', 9100, tsplCommands);
        console.log('Print successful');
    } catch (error) {
        console.error('Print failed:', error);
    }
}
```

#### 3. Print HTML Content

```html
<div id="receiptContent">
    <h2>Order Receipt</h2>
    <p>Order #12345</p>
    <p>Total: $99.99</p>
</div>

<script>
async function printReceipt() {
    try {
        const result = await cordova.plugins.POSPrinter.printHTML('192.168.1.210', 9100, 'receiptContent');
        console.log('HTML printed successfully');
    } catch (error) {
        console.error('Print failed:', error);
    }
}
</script>
```

### Node.js/NPM Module API

For browser-based or Node.js applications:

```javascript
const AlphaPrinter = require('cordova-plugin-pos-printer');

const printer = new AlphaPrinter({
    ip: '192.168.1.210',
    port: 9100  // Optional, defaults to 9100
});

// Print HTML div (browser only - requires html2canvas)
async function print() {
    try {
        await printer.printDiv('contentId');
        console.log('Printed successfully');
    } catch (error) {
        console.error('Print error:', error);
    }
}
```

## API Reference

### Cordova Plugin Methods

All methods return Promises and are available via `cordova.plugins.POSPrinter`:

#### `print(ip, port, data)`

Sends raw TSPL commands to the printer.

- **Parameters:**
  - `ip` (string) - Printer IP address
  - `port` (number) - Printer port (typically 9100)
  - `data` (string) - TSPL commands to send
- **Returns:** Promise\<string\> - Success message
- **Throws:** Error if connection fails or invalid parameters

#### `printHTML(ip, port, divId)`

Prints an HTML element by ID.

- **Parameters:**
  - `ip` (string) - Printer IP address
  - `port` (number) - Printer port
  - `divId` (string) - ID of HTML element to print
- **Returns:** Promise\<string\> - Success message
- **Throws:** Error if element not found or connection fails

#### `testConnection(ip, port)`

Tests connectivity to the printer.

- **Parameters:**
  - `ip` (string) - Printer IP address
  - `port` (number) - Printer port
- **Returns:** Promise\<string\> - Connection status message
- **Throws:** Error if connection fails

### NPM Module (AlphaPrinter class)

#### `constructor(config)`

Creates a new printer instance.

- **Parameters:**
  - `config.ip` (string, optional) - Printer IP address
  - `config.port` (number, optional) - Printer port (default: 9100)

#### `divToImage(divId)`

Converts HTML div to base64 PNG image (browser only).

- **Parameters:**
  - `divId` (string) - ID of div element
- **Returns:** Promise\<string\> - Base64 encoded PNG

#### `formatTSPLWithImage(base64Image)`

Generates TSPL commands for printing an image.

- **Parameters:**
  - `base64Image` (string) - Base64 encoded image
- **Returns:** string - TSPL command string

#### `printDiv(divId)`

Prints an HTML div element as an image.

- **Parameters:**
  - `divId` (string) - ID of div to print
- **Returns:** Promise\<string\> - Success message

## Complete Example

```html
<!DOCTYPE html>
<html>
<head>
    <title>Printer Test</title>
</head>
<body>
    <h1>POS Printer Test</h1>

    <input type="text" id="printerIP" value="192.168.1.210">
    <button onclick="testPrinter()">Test Connection</button>
    <button onclick="printSample()">Print Sample</button>

    <div id="printContent" style="padding: 20px; border: 1px solid black;">
        <h2>Sample Label</h2>
        <p>Product: Widget A</p>
        <p>SKU: 12345</p>
        <p>Price: $19.99</p>
    </div>

    <script src="cordova.js"></script>
    <script>
        document.addEventListener('deviceready', onReady);

        function onReady() {
            console.log('Cordova ready');
        }

        async function testPrinter() {
            const ip = document.getElementById('printerIP').value;
            try {
                const result = await cordova.plugins.POSPrinter.testConnection(ip, 9100);
                alert('Success: ' + result);
            } catch (error) {
                alert('Error: ' + error);
            }
        }

        async function printSample() {
            const ip = document.getElementById('printerIP').value;

            // Option 1: Print TSPL commands
            const tspl = 'SIZE 80 mm,60 mm\nCLS\nTEXT 100,100,"3",0,1,1,"SAMPLE"\nPRINT 1\n';
            try {
                await cordova.plugins.POSPrinter.print(ip, 9100, tspl);
                alert('Print successful');
            } catch (error) {
                alert('Print failed: ' + error);
            }

            // Option 2: Print HTML content
            // try {
            //     await cordova.plugins.POSPrinter.printHTML(ip, 9100, 'printContent');
            //     alert('HTML print successful');
            // } catch (error) {
            //     alert('Print failed: ' + error);
            // }
        }
    </script>
</body>
</html>
```

## Requirements

### Platform Support

- ✅ **Android** - Cordova Android 7.0.0 or higher
- ❌ **iOS** - Not currently supported

### Printer Requirements

- Network-enabled thermal printer
- TSPL (Thermal Sense Programming Language) support
- Accessible via TCP/IP (typically port 9100)
- Tested with POS-9210 and similar TSPL-compatible printers

### Network Requirements

- Printer and device must be on the same network
- Port 9100 must be accessible (or custom port)
- INTERNET permission (automatically added for Android)

### Dependencies (NPM Module Only)

For the Node.js/browser module, the following are required:

```json
{
  "html2canvas": "^1.4.1",
  "base64-arraybuffer": "^1.0.2",
  "net": "^1.0.2"
}
```

These are automatically installed with the package.

## Troubleshooting

### Connection Timeout

**Symptom:** Print operations hang or timeout after 5 seconds

**Solutions:**
- Verify printer IP address is correct
- Check that device and printer are on same network
- Ensure printer is powered on and connected to network
- Test with `testConnection()` method first
- Check firewall settings allow port 9100

### Element Not Found Error

**Symptom:** `printHTML()` fails with "Element not found" error

**Solutions:**
- Verify the div ID is correct
- Ensure the element exists in the DOM before calling print
- Wait for `deviceready` event before printing
- Check for typos in the element ID

### Print Output is Blank

**Symptom:** Printer prints but output is blank

**Solutions:**
- Verify TSPL command syntax
- Check printer label size matches commands
- Ensure TEXT/BARCODE coordinates are within printable area
- For HTML printing, ensure the div has content and is visible

### Invalid Parameter Errors

**Symptom:** Method calls fail with validation errors

**Solutions:**
- Ensure IP is a string (e.g., '192.168.1.210', not without quotes)
- Port must be a number between 1-65535
- All required parameters must be provided
- Check parameter types match the API documentation

### Resource Leak / Memory Issues

**Symptom:** App becomes slow after many print operations

**Solution:**
- This has been fixed in v1.0.0 with proper resource cleanup
- Update to the latest version of the plugin

## Building the Test App

The plugin includes a test application in `test-printer/`:

```bash
cd test-printer
cordova platform add android
cordova build android
cordova run android
```

The test app provides a UI to:
- Configure printer IP and port
- Test connection
- Print sample TSPL commands
- Print HTML content

## TSPL Command Reference

Common TSPL commands for label printing:

```
SIZE 80 mm, 60 mm          Label size
GAP 3 mm, 0 mm             Gap between labels
DIRECTION 1                Print direction
CLS                        Clear buffer
TEXT x,y,"font",rotation,x-mul,y-mul,"content"
BARCODE x,y,"type",height,readable,rotation,narrow,wide,"code"
PRINT quantity             Print labels
```

For complete TSPL documentation, consult your printer manufacturer's manual.

## License

MIT License

Copyright (c) 2024 Marcin Rodak

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.

## Author

Marcin Rodak
Contact: m.rodak75@gmail.com

## Contributing

Issues and pull requests are welcome! Please report bugs or request features through the GitHub issue tracker.

## Changelog

### Version 1.0.0 (2024)

**Major Improvements:**
- ✅ Implemented missing `printHTML` action in Android
- ✅ Implemented missing `testConnection` action in Android
- ✅ Fixed critical resource leak in socket connections
- ✅ Added 5-second timeout to prevent hanging
- ✅ Added comprehensive input validation
- ✅ Fixed missing dependencies in package.json
- ✅ Fixed missing net module import in index.js
- ✅ Created functional test application
- ✅ Updated documentation to match implementation

**Bug Fixes:**
- Fixed socket not closing on errors
- Fixed null reference error when div doesn't exist
- Fixed package installation issues
- Fixed NPM module import errors

**Breaking Changes:**
- None - all changes are backwards compatible
