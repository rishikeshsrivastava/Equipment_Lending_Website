document.addEventListener('DOMContentLoaded', function () {
  const signupForm = document.querySelector('form'); // target the actual form
  signupForm.style.opacity = 0;

  // Fade in effect
  setTimeout(() => {
    signupForm.style.transition = 'opacity 1s ease-in-out';
    signupForm.style.opacity = 1;
  }, 500);

  const signupButton = document.querySelector('button[type="submit"]');
  
  signupButton.addEventListener('click', function (event) {
    event.preventDefault(); // stop auto-submit first
    
    const usernameInput = document.querySelector('input[name="username"]');
    const passwordInput = document.querySelector('input[name="password"]');
    const confirmPasswordInput = document.querySelector('input[name="confirm-password"]');

    // ✅ Basic validation
    const isValid = usernameInput.checkValidity() &&
                    passwordInput.checkValidity() &&
                    confirmPasswordInput.checkValidity() &&
                    (passwordInput.value === confirmPasswordInput.value);

    if (!isValid) {
      signupForm.classList.add('shake');

      setTimeout(() => {
        signupForm.classList.remove('shake');
      }, 1000);

      if (passwordInput.value !== confirmPasswordInput.value) {
        alert("Passwords do not match!");
      }
    } else {
      // ✅ If everything is okay → submit the form
      signupForm.submit();
    }
  });
}); 
