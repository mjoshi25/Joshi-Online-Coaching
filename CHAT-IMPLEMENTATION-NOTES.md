# Teacher & Student Chat

Added a batch-based communication area at `/tutor-connect/chat`.

- Batch group chat: the assigned teacher and currently enrolled families can read and post messages.
- Private chat: a teacher can select an enrolled family; that family can reply privately to the assigned teacher.
- Every message is persisted in MongoDB (`coaching_chat_messages`).
- New-message notifications are sent to the relevant teacher or enrolled families.
- Access is checked on every page view and message submission against current batch assignment/enrolment. A family cannot access another family's private thread.
- Messages are limited to 2,000 characters. The feature uses the existing authenticated web session and CSRF protection.
- The existing Tutor Connect enquiry conversation is unchanged.

This implementation is text-only; attachments, read receipts, typing indicators and real-time WebSocket delivery are not included.


## Private tuition chat availability update

- The chat inbox now lists each existing multi-subject tuition request as a private teacher-parent conversation, even when no active batch exists.
- Private tuition messages are stored in the existing chat collection and are authorized against the request's parent and assigned tutor on every read and send.
- Batch group/private chat remains available separately for active enrolled batches.
- The inbox automatically opens the most recent tuition request when no batch is selected.

- Existing Tutor Connect one-to-one enquiries are now surfaced directly in the chat inbox; message sends reuse the existing enquiry messaging service and preserve its participant authorization and notification behavior.
