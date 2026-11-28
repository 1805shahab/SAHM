<?php
// Public market endpoints work without an API key.
// An optional key belongs only in the PHP server environment, never in Android.
$marketBaseUrl = getenv('SAHM_MARKET_BASE_URL') ?: 'https://api.psxlens.com';
$marketApiKey = getenv('PSX_LENS_API_KEY') ?: '';
$marketSyncEnabled = getenv('SAHM_MARKET_SYNC') !== '0';
$marketRefreshSeconds = 300;
$marketRetrySeconds = 60;
