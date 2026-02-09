const statusText = document.getElementById("status-text");
const logArea = document.getElementById("log");
const idField = document.getElementById("target-id");

function appendLog(message) {
  const timestamp = new Date().toLocaleTimeString();
  logArea.value += `[${timestamp}] ${message}\n`;
  logArea.scrollTop = logArea.scrollHeight;
}

async function sendAction(action) {
  statusText.textContent = `Sending ${action}...`;
  try {
    const response = await fetch("/api/action", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        action,
        id: idField.value.trim(),
      }),
    });

    if (!response.ok) {
      const errorText = await response.text();
      appendLog(`Error: ${errorText}`);
      statusText.textContent = "Error sending command";
      return;
    }

    const payload = await response.json();
    appendLog(payload.message);
    statusText.textContent = "Ready for commands";
  } catch (error) {
    appendLog(`Network error: ${error.message}`);
    statusText.textContent = "Network error";
  }
}

document.querySelectorAll(".actions button").forEach((button) => {
  button.addEventListener("click", () => sendAction(button.dataset.action));
});

appendLog("Console initialized. Select an action on the left.");
