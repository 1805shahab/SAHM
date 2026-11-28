<?php
// The lecture's Base64 approach: image bytes are sent as a normal POST field.
function validated_photo($encoded)
{
    if (!is_string($encoded) || strlen($encoded) > 350000) {
        respond(0, 'Choose a smaller photo (maximum 256 KB).', array(), 400);
    }
    $bytes = base64_decode($encoded, true);
    if ($bytes === false || strlen($bytes) === 0 || strlen($bytes) > 262144) {
        respond(0, 'Invalid photo data. Please choose another image.', array(), 400);
    }
    $info = @getimagesizefromstring($bytes);
    if (!$info || $info[2] !== IMAGETYPE_JPEG || $info[0] > 512 || $info[1] > 512) {
        respond(0, 'Photo must be a JPEG no larger than 512 by 512 pixels.', array(), 400);
    }
    // Store bytes in MySQL only; these bytes are never executed or served as PHP.
    return base64_encode($bytes);
}
