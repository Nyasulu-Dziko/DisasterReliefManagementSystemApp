const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

// Send notifications to a specific topic
exports.sendNotificationToTopic = functions.https.onCall(async (data, context) => {
    const { title, body, topic } = data;

    const message = {
        notification: { title, body },
        topic: topic,
    };

    try {
        await admin.messaging().send(message);
        return { success: true };
    } catch (error) {
        console.error("Error sending notification:", error);
        throw new functions.https.HttpsError(
            "internal",
            "Notification failed"
        );
    }
});
