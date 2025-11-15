var exec = require('cordova/exec');

var MixedContent = {
    /**
     * Enable mixed content (allows HTTP content on HTTPS pages)
     * This is automatically enabled when the plugin loads
     * @param {Function} success - Success callback
     * @param {Function} error - Error callback
     */
    enable: function(success, error) {
        exec(success, error, 'MixedContent', 'enable', []);
    },

    /**
     * Disable mixed content (blocks HTTP content on HTTPS pages)
     * @param {Function} success - Success callback
     * @param {Function} error - Error callback
     */
    disable: function(success, error) {
        exec(success, error, 'MixedContent', 'disable', []);
    },

    /**
     * Set mixed content mode
     * @param {String} mode - Mode: 'always', 'never', or 'compatibility'
     *   - 'always': Always allow mixed content (HTTP on HTTPS)
     *   - 'never': Never allow mixed content
     *   - 'compatibility': Allow mixed content for secure origins only
     * @param {Function} success - Success callback
     * @param {Function} error - Error callback
     */
    setMode: function(mode, success, error) {
        if (typeof mode !== 'string') {
            if (error) {
                error('Mode must be a string: always, never, or compatibility');
            }
            return;
        }
        exec(success, error, 'MixedContent', 'setMode', [mode]);
    }
};

module.exports = MixedContent;
