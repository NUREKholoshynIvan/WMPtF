from django import forms
from .models import Booking

class BookingForm(forms.ModelForm):
    class Meta:
        model = Booking
        fields = ['guest_name', 'room', 'check_in_plan', 'check_out_plan']
        widgets = {
            'check_in_plan': forms.DateInput(attrs={'type': 'date'}),
            'check_out_plan': forms.DateInput(attrs={'type': 'date'}),
        }
