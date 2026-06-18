from django.contrib.auth.models import AbstractUser
from django.db import models

class User(AbstractUser):
    ROLE_CONCIERGE = 'concierge'
    ROLE_ADMIN = 'admin'
    ROLE_CHOICES = [
        (ROLE_CONCIERGE, 'Консьєрж'),
        (ROLE_ADMIN, 'Адміністратор'),
    ]
    role = models.CharField(max_length=20, choices=ROLE_CHOICES, default=ROLE_CONCIERGE, verbose_name='Роль')

    def is_admin_role(self):
        return self.role == self.ROLE_ADMIN

    class Meta:
        verbose_name = 'Користувач'
        verbose_name_plural = 'Користувачі'
