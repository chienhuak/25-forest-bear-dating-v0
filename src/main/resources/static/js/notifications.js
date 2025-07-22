export function showNotification(message, duration = 3000) {
  const notification = document.getElementById('notification');
  const content = notification.querySelector('.notification-content');
  
  content.textContent = message;
  notification.classList.remove('hidden');
  
  setTimeout(() => {
    notification.classList.add('hidden');
  }, duration);
}