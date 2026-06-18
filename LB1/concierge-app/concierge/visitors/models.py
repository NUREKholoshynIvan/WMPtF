from django.db import models

class Visitor(models.Model):
    name = models.CharField(max_length=100, verbose_name="Ім'я")
    entered_at = models.DateTimeField(auto_now_add=True, verbose_name="Час входу")
    exited_at = models.DateTimeField(null=True, blank=True, verbose_name="Час виходу")

    def is_inside(self):
        return self.exited_at is None

    def __str__(self):
        return self.name

    class Meta:
        verbose_name = "Відвідувач"
        verbose_name_plural = "Відвідувачі"
        ordering = ["-entered_at"]
