-- le compte user devient celui du client Ali Ben Salah (même email que dans appareil-service)
UPDATE app_user SET email = 'ali@example.com' WHERE username = 'user';
