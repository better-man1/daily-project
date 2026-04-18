async function test() {
  try {
    console.log('Logging in...');
    const loginRes = await fetch('http://localhost:8090/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: 'admin', password: 'admin123' })
    });
    const loginData = await loginRes.json();
    if (loginData.code !== 200) throw new Error('Login failed: ' + loginData.message);
    
    const token = loginData.data.token;
    const user = loginData.data.user;
    console.log('Login successful. Role:', user.role);

    console.log('Fetching user list...');
    const usersRes = await fetch('http://localhost:8090/api/users/list', {
      headers: { Authorization: `Bearer ${token}` }
    });
    const usersData = await usersRes.json();
    console.log('Users found:', usersData.data.length);

    console.log('Fetching configs...');
    const configsRes = await fetch('http://localhost:8090/api/users/configs', {
      headers: { Authorization: `Bearer ${token}` }
    });
    const configsData = await configsRes.json();
    console.log('Configs found:', configsData.data.length);
    const allowReg = configsData.data.find(c => c.configKey === 'allow_registration');
    console.log('Allow Registration value:', allowReg ? allowReg.configValue : 'NOT FOUND');

  } catch (err) {
    console.error('Test failed:', err.message);
  }
}

test();
