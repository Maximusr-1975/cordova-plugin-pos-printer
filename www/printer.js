var exec = require('cordova/exec');

var POSPrinter = {
    print: function(ip, port, data) {
        return new Promise((resolve, reject) => {
            // Input validation
            if (!ip || typeof ip !== 'string') {
                reject(new Error('Invalid IP address'));
                return;
            }
            if (!port || typeof port !== 'number' || port < 1 || port > 65535) {
                reject(new Error('Invalid port number (must be 1-65535)'));
                return;
            }
            if (!data || typeof data !== 'string') {
                reject(new Error('Invalid print data'));
                return;
            }

            exec(resolve, reject, 'POSPrinter', 'print', [ip, port, data]);
        });
    },

    printHTML: function(ip, port, divId) {
        return new Promise((resolve, reject) => {
            // Input validation
            if (!ip || typeof ip !== 'string') {
                reject(new Error('Invalid IP address'));
                return;
            }
            if (!port || typeof port !== 'number' || port < 1 || port > 65535) {
                reject(new Error('Invalid port number (must be 1-65535)'));
                return;
            }
            if (!divId || typeof divId !== 'string') {
                reject(new Error('Invalid div ID'));
                return;
            }

            // Check if element exists
            const element = document.getElementById(divId);
            if (!element) {
                reject(new Error('Element not found: ' + divId));
                return;
            }

            const content = element.outerHTML;
            exec(resolve, reject, 'POSPrinter', 'printHTML', [ip, port, content]);
        });
    },

    testConnection: function(ip, port) {
        return new Promise((resolve, reject) => {
            // Input validation
            if (!ip || typeof ip !== 'string') {
                reject(new Error('Invalid IP address'));
                return;
            }
            if (!port || typeof port !== 'number' || port < 1 || port > 65535) {
                reject(new Error('Invalid port number (must be 1-65535)'));
                return;
            }

            exec(resolve, reject, 'POSPrinter', 'testConnection', [ip, port]);
        });
    }
};

module.exports = POSPrinter;