from django import forms
from .models import Visitor

class EnterForm(forms.ModelForm):
    class Meta:
        model = Visitor
        fields = ["name"]
        labels = {"name": "Ім'я відвідувача"}
        widgets = {"name": forms.TextInput(attrs={"placeholder": "Введіть ім'я", "class": "form-input"})}
