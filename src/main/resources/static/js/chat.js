import { showNotification } from './notifications.js';

const matches = [
  { 
    id: "alice", 
    name: "Alice", 
    lastMessage: "See you soon!", 
    photo: "https://images.pexels.com/photos/774909/pexels-photo-774909.jpeg",
    isPermanent: true 
  },
  { 
    id: "bob", 
    name: "Bob", 
    lastMessage: "Good night!", 
    photo: "https://images.pexels.com/photos/220453/pexels-photo-220453.jpeg",
    isPermanent: false 
  }
];

const messages = {
  alice: [
    { from: "Alice", content: "Hi there! 👋", time: "10:00" },
    { from: "Me", content: "Hello! How are you?", time: "10:01" },
    { from: "Alice", content: "I'm good! I saw you like hiking too!", time: "10:02" },
    { from: "Me", content: "Yes! I love exploring new trails! 🏃‍♂️", time: "10:03" }
  ],
  bob: [
    { from: "Bob", content: "Hey! Nice to meet you!", time: "09:30" },
    { from: "Me", content: "Nice to meet you too! 😊", time: "09:31" }
  ]
};

let currentChat = null;
let chatTimer = null;

function createMatchList() {
  const matchesList = document.createElement('div');
  matchesList.className = 'matches-list';

  matches.forEach(match => {
    const matchItem = document.createElement('div');
    matchItem.className = 'match-item';
    matchItem.dataset.id = match.id;
    
    matchItem.innerHTML = `
      <img src="${match.photo}" alt="${match.name}" class="match-avatar">
      <div class="match-details">
        <div class="match-name">${match.name}</div>
        <div class="last-message">${match.lastMessage}</div>
      </div>
    `;

    matchItem.addEventListener('click', () => openChat(match));
    matchesList.appendChild(matchItem);
  });

  return matchesList;
}

function createChatContainer() {
  const container = document.createElement('div');
  container.className = 'chat-container';
  container.innerHTML = `
    <div class="chat-placeholder">
      Select a match to start chatting
    </div>
  `;
  return container;
}

function formatTime() {
  const now = new Date();
  return `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
}

function startChatTimer(chatHeader) {
  if (chatTimer) clearInterval(chatTimer);
  
  let timeLeft = 10 * 60; // 10 minutes in seconds
  const timerDisplay = document.createElement('div');
  timerDisplay.className = 'chat-timer';
  chatHeader.appendChild(timerDisplay);

  chatTimer = setInterval(() => {
    const minutes = Math.floor(timeLeft / 60);
    const seconds = timeLeft % 60;
    timerDisplay.textContent = `${minutes}:${String(seconds).padStart(2, '0')}`;

    if (timeLeft <= 0) {
      clearInterval(chatTimer);
      endChat();
      return;
    }
    timeLeft--;
  }, 1000);
}

function endChat() {
  const chatContainer = document.querySelector('.chat-container');
  chatContainer.innerHTML = `
    <div class="chat-ended">
      Chat room has ended
    </div>
  `;
  if (chatTimer) clearInterval(chatTimer);
}

function openChat(match) {
  currentChat = match;
  const chatMessages = messages[match.id] || [];
  
  // Update active state in match list
  document.querySelectorAll('.match-item').forEach(item => {
    item.classList.toggle('active', item.dataset.id === match.id);
  });

  const chatContainer = document.querySelector('.chat-container');
  chatContainer.innerHTML = `
    <div class="chat-header">
      <div class="chat-title">${match.name}</div>
      <button class="block-button">Block</button>
    </div>
    <div class="chat-messages"></div>
    <div class="chat-input">
      <input type="text" class="message-input" placeholder="Type a message...">
      <button class="send-button">Send</button>
    </div>
  `;

  // Display messages
  const messagesContainer = chatContainer.querySelector('.chat-messages');
  chatMessages.forEach(msg => {
    const messageEl = document.createElement('div');
    messageEl.className = `message ${msg.from === 'Me' ? 'sent' : 'received'}`;
    messageEl.innerHTML = `
      ${msg.content}
      <div class="message-time">${msg.time}</div>
    `;
    messagesContainer.appendChild(messageEl);
  });

  // Scroll to bottom
  messagesContainer.scrollTop = messagesContainer.scrollHeight;

  // Start timer for temporary chats
  if (!match.isPermanent) {
    startChatTimer(chatContainer.querySelector('.chat-header'));
  }

  // Add event listeners
  const input = chatContainer.querySelector('.message-input');
  const sendButton = chatContainer.querySelector('.send-button');
  const blockButton = chatContainer.querySelector('.block-button');

  const sendMessage = () => {
    const content = input.value.trim();
    if (!content) return;

    const time = formatTime();
    const messageEl = document.createElement('div');
    messageEl.className = 'message sent';
    messageEl.innerHTML = `
      ${content}
      <div class="message-time">${time}</div>
    `;
    messagesContainer.appendChild(messageEl);
    messagesContainer.scrollTop = messagesContainer.scrollHeight;
    
    input.value = '';

    // Simulate received message
    setTimeout(() => {
      const responses = ["That's interesting!", "Tell me more!", "I see!", "Cool! 😊"];
      const response = responses[Math.floor(Math.random() * responses.length)];
      
      const responseEl = document.createElement('div');
      responseEl.className = 'message received';
      responseEl.innerHTML = `
        ${response}
        <div class="message-time">${formatTime()}</div>
      `;
      messagesContainer.appendChild(responseEl);
      messagesContainer.scrollTop = messagesContainer.scrollHeight;
    }, 1000 + Math.random() * 2000);
  };

  sendButton.addEventListener('click', sendMessage);
  input.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') sendMessage();
  });

  blockButton.addEventListener('click', () => {
    showNotification(`You have blocked ${match.name}`);
    endChat();
  });
}

function initializeChatPage() {
  const chatPage = document.createElement('main');
  chatPage.className = 'chat-page';
  chatPage.style.display = 'none';

  chatPage.appendChild(createMatchList());
  chatPage.appendChild(createChatContainer());

  document.querySelector('#app').appendChild(chatPage);

  // Add navigation handling
  document.querySelectorAll('.nav-links button').forEach(button => {
    button.addEventListener('click', () => {
      const page = button.dataset.page;
      document.querySelectorAll('.nav-links button').forEach(btn => {
        btn.classList.toggle('active', btn === button);
      });
      
      if (page === 'home') {
        document.getElementById('home-page').style.display = 'block';
        chatPage.style.display = 'none';
        // 重新初始化首頁的用戶卡片
        if (window.initializeHomePage) {
          window.initializeHomePage();
        }
      } else if (page === 'messages') {
        document.getElementById('home-page').style.display = 'none';
        chatPage.style.display = 'flex';
      }
    });
  });
}

// Initialize when DOM is loaded
document.addEventListener('DOMContentLoaded', initializeChatPage);