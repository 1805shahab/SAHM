<?php
function visible_thesis($thesisId, $viewer)
{
    $item = first_row("SELECT t.*, u.full_name, u.handle,
        (SELECT COUNT(*) FROM likes WHERE thesis_id = t.id) AS likes,
        (SELECT COUNT(*) FROM comments WHERE thesis_id = t.id) AS comments,
        (SELECT COUNT(*) FROM likes WHERE thesis_id = t.id AND user_id = $viewer) AS is_liked
        FROM theses t INNER JOIN users u ON u.id = t.user_id
        WHERE t.id = $thesisId AND (t.visibility = 'public' OR t.user_id = $viewer)");
    if (!$item) {
        respond(0, 'Thesis not found or is private.', array(), 404);
    }
    return $item;
}
