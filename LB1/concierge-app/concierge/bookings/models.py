from django.db import models
from django.conf import settings

class Room(models.Model):
    name = models.CharField(max_length=100, verbose_name='Назва')
    capacity = models.PositiveIntegerField(default=1, verbose_name='Місткість')

    def __str__(self):
        return self.name

    class Meta:
        verbose_name = 'Приміщення'
        verbose_name_plural = 'Приміщення'

class Booking(models.Model):
    STATUS_BOOKED = 'booked'
    STATUS_CHECKEDIN = 'checked_in'
    STATUS_CHECKEDOUT = 'checked_out'
    STATUS_CHOICES = [
        (STATUS_BOOKED, 'Заброньовано'),
        (STATUS_CHECKEDIN, 'Заїхав'),
        (STATUS_CHECKEDOUT, 'Виїхав'),
    ]

    guest_name = models.CharField(max_length=100, verbose_name='Гість')
    room = models.ForeignKey(Room, on_delete=models.CASCADE, verbose_name='Приміщення')
    check_in_plan = models.DateField(verbose_name='Планова дата заїзду')
    check_out_plan = models.DateField(verbose_name='Планова дата виїзду')
    check_in_actual = models.DateTimeField(null=True, blank=True, verbose_name='Фактичний заїзд')
    check_out_actual = models.DateTimeField(null=True, blank=True, verbose_name='Фактичний виїзд')
    status = models.CharField(max_length=20, choices=STATUS_CHOICES, default=STATUS_BOOKED)
    created_by = models.ForeignKey(settings.AUTH_USER_MODEL, on_delete=models.SET_NULL, null=True)
    created_at = models.DateTimeField(auto_now_add=True)

    def __str__(self):
        return f'{self.guest_name} — {self.room}'

    class Meta:
        verbose_name = 'Бронювання'
        verbose_name_plural = 'Бронювання'
        ordering = ['-created_at']
