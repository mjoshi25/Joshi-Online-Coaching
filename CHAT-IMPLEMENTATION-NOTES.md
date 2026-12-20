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
