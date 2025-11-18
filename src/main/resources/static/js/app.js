const API_BASE = '/api';
let authToken = localStorage.getItem('authToken');
let isLoggedIn = !!authToken;

document.addEventListener('DOMContentLoaded', () => {
    initializeApp();
    setupEventListeners();
    loadProperties();
    updateAuthUI();
});

function setupEventListeners() {
    const modal = document.getElementById('authModal');
    const authLink = document.getElementById('authLink');
    const closeBtn = document.getElementsByClassName('close')[0];
    const toggleAuth = document.getElementById('toggleAuth');
    const authForm = document.getElementById('authForm');

    authLink.onclick = () => {
        if (isLoggedIn) {
            logout();
        } else {
            modal.style.display = 'block';
            showLoginForm();
        }
    };

    closeBtn.onclick = () => modal.style.display = 'none';
    
    window.onclick = (event) => {
        if (event.target == modal) {
            modal.style.display = 'none';
        }
    };

    toggleAuth.onclick = (e) => {
        e.preventDefault();
        const registerFields = document.getElementById('registerFields');
        if (registerFields.style.display === 'none') {
            showRegisterForm();
        } else {
            showLoginForm();
        }
    };

    authForm.onsubmit = (e) => {
        e.preventDefault();
        const registerFields = document.getElementById('registerFields');
        if (registerFields.style.display === 'none') {
            login();
        } else {
            register();
        }
    };
}

function showLoginForm() {
    document.getElementById('modalTitle').textContent = 'Login';
    document.getElementById('registerFields').style.display = 'none';
    document.getElementById('toggleAuth').textContent = 'Don\'t have an account? Register';
}

function showRegisterForm() {
    document.getElementById('modalTitle').textContent = 'Register';
    document.getElementById('registerFields').style.display = 'block';
    document.getElementById('toggleAuth').textContent = 'Already have an account? Login';
}

async function register() {
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const firstName = document.getElementById('firstName').value;
    const lastName = document.getElementById('lastName').value;
    const phoneNumber = document.getElementById('phoneNumber').value;

    try {
        const response = await fetch(`${API_BASE}/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password, firstName, lastName, phoneNumber, role: 'USER' })
        });

        if (response.ok) {
            alert('Registration successful! Please check your email to verify your account.');
            showLoginForm();
        } else {
            const error = await response.text();
            alert('Registration failed: ' + error);
        }
    } catch (error) {
        alert('Error during registration: ' + error.message);
    }
}

async function login() {
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;

    try {
        const response = await fetch(`${API_BASE}/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email, password })
        });

        if (response.ok) {
            const data = await response.json();
            authToken = data.token;
            localStorage.setItem('authToken', authToken);
            isLoggedIn = true;
            document.getElementById('authModal').style.display = 'none';
            updateAuthUI();
            loadRecommendations();
        } else {
            alert('Login failed. Please check your credentials.');
        }
    } catch (error) {
        alert('Error during login: ' + error.message);
    }
}

function logout() {
    authToken = null;
    localStorage.removeItem('authToken');
    isLoggedIn = false;
    updateAuthUI();
    document.getElementById('recommendationsList').innerHTML = '<p class="loading">Please log in to see personalized recommendations.</p>';
}

function updateAuthUI() {
    const authLink = document.getElementById('authLink');
    authLink.textContent = isLoggedIn ? 'Logout' : 'Login';
}

function initializeApp() {
    const today = new Date().toISOString().split('T')[0];
    const tomorrow = new Date(Date.now() + 86400000).toISOString().split('T')[0];
    document.getElementById('checkIn').value = today;
    document.getElementById('checkOut').value = tomorrow;
    
    if (isLoggedIn) {
        loadRecommendations();
    }
}

async function searchProperties() {
    const destination = document.getElementById('searchDestination').value;
    const checkIn = document.getElementById('checkIn').value;
    const checkOut = document.getElementById('checkOut').value;
    const guests = document.getElementById('guests').value;

    if (!destination) {
        alert('Please enter a destination');
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/properties/search?city=${destination}&minPrice=0&maxPrice=10000`);
        const properties = await response.json();
        displayProperties(properties);
        
        if (isLoggedIn) {
            saveSearchHistory(destination, checkIn, checkOut, guests);
        }
    } catch (error) {
        console.error('Error searching properties:', error);
        alert('Error searching properties');
    }
}

async function saveSearchHistory(destination, checkIn, checkOut, guests) {
    try {
        await fetch(`${API_BASE}/search-history`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${authToken}`
            },
            body: JSON.stringify({
                destination,
                checkInDate: checkIn,
                checkOutDate: checkOut,
                numberOfGuests: parseInt(guests)
            })
        });
    } catch (error) {
        console.error('Error saving search history:', error);
    }
}

async function loadProperties() {
    try {
        const response = await fetch(`${API_BASE}/properties`);
        const properties = await response.json();
        displayProperties(properties.slice(0, 12));
    } catch (error) {
        console.error('Error loading properties:', error);
    }
}

function displayProperties(properties) {
    const container = document.getElementById('propertiesList');
    
    if (properties.length === 0) {
        container.innerHTML = '<p class="loading">No properties found. Try different search criteria.</p>';
        return;
    }

    container.innerHTML = properties.map(property => `
        <div class="property-card">
            <div class="property-image">🏨</div>
            <div class="property-details">
                <div class="property-name">${property.name}</div>
                <div class="property-location">📍 ${property.city}, ${property.country}</div>
                <div class="property-amenities">
                    ${property.amenities.slice(0, 3).map(a => `<span class="amenity-badge">${a}</span>`).join('')}
                </div>
                ${property.sustainabilityScore > 0.7 ? `
                    <span class="sustainability-badge">🌱 Eco-Friendly ${(property.sustainabilityScore * 100).toFixed(0)}%</span>
                ` : ''}
                ${property.averageRating > 0 ? `
                    <div style="margin-top: 0.5rem;">⭐ ${property.averageRating.toFixed(1)} (${property.totalReviews} reviews)</div>
                ` : ''}
                <div class="property-price">$${property.pricePerNight}/night</div>
                <button class="btn btn-primary" style="width: 100%; margin-top: 1rem;" onclick="bookProperty(${property.id})">Book Now</button>
            </div>
        </div>
    `).join('');
}

function filterProperties() {
    const sustainableOnly = document.getElementById('sustainableFilter').checked;
    
    fetch(`${API_BASE}/properties`)
        .then(response => response.json())
        .then(properties => {
            if (sustainableOnly) {
                properties = properties.filter(p => p.sustainabilityScore > 0.7);
            }
            displayProperties(properties.slice(0, 12));
        });
}

async function generateItinerary() {
    const destination = document.getElementById('itineraryDestination').value;
    const days = parseInt(document.getElementById('itineraryDays').value);
    const budget = document.getElementById('itineraryBudget').value;
    const prompt = document.getElementById('itineraryPrompt').value;

    if (!destination || !days) {
        alert('Please enter destination and number of days');
        return;
    }

    const resultDiv = document.getElementById('itineraryResult');
    const contentDiv = document.getElementById('itineraryContent');
    
    resultDiv.style.display = 'block';
    contentDiv.innerHTML = '<p class="loading">🤖 AI is planning your perfect trip... This may take a moment.</p>';

    try {
        const response = await fetch(`${API_BASE}/ai/itinerary`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ destination, days, budget, prompt })
        });

        const data = await response.json();
        contentDiv.innerHTML = `<pre>${data.itinerary}</pre>`;
    } catch (error) {
        contentDiv.innerHTML = '<p style="color: red;">Error generating itinerary. Please try again.</p>';
        console.error('Error:', error);
    }
}

async function loadRecommendations() {
    if (!isLoggedIn) {
        document.getElementById('recommendationsList').innerHTML = '<p class="loading">Please log in to see personalized recommendations.</p>';
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/ai/recommendations?limit=6`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });

        if (response.ok) {
            const recommendations = await response.json();
            const container = document.getElementById('recommendationsList');
            
            if (recommendations.length === 0) {
                container.innerHTML = '<p class="loading">Start searching and booking to get personalized recommendations!</p>';
            } else {
                displayProperties(recommendations);
            }
        }
    } catch (error) {
        console.error('Error loading recommendations:', error);
    }
}

function bookProperty(propertyId) {
    if (!isLoggedIn) {
        alert('Please log in to book a property');
        document.getElementById('authModal').style.display = 'block';
        showLoginForm();
        return;
    }

    const checkIn = document.getElementById('checkIn').value;
    const checkOut = document.getElementById('checkOut').value;
    const guests = document.getElementById('guests').value;

    if (!checkIn || !checkOut) {
        alert('Please select check-in and check-out dates');
        window.scrollTo({ top: 0, behavior: 'smooth' });
        return;
    }

    fetch(`${API_BASE}/bookings`, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${authToken}`
        },
        body: JSON.stringify({
            propertyId,
            checkInDate: checkIn,
            checkOutDate: checkOut,
            numberOfGuests: parseInt(guests),
            specialRequests: ''
        })
    })
    .then(response => {
        if (response.ok) {
            return response.json();
        } else {
            throw new Error('Booking failed');
        }
    })
    .then(booking => {
        alert(`Booking confirmed! Confirmation code: ${booking.confirmationCode}`);
    })
    .catch(error => {
        alert('Error creating booking: ' + error.message);
    });
}
