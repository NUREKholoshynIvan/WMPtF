from django.shortcuts import render, get_object_or_404, redirect
from django.contrib.auth.decorators import login_required
from django.utils import timezone
from .models import Booking, Room
from .forms import BookingForm

@login_required
def bookings_list(request):
    form = BookingForm(request.POST or None)
    if request.method == 'POST' and form.is_valid():
        booking = form.save(commit=False)
        booking.created_by = request.user
        booking.save()
        return redirect('bookings_list')

    bookings = Booking.objects.select_related('room').all()
    return render(request, 'bookings/list.html', {'form': form, 'bookings': bookings})

@login_required
def checkin(request, pk):
    booking = get_object_or_404(Booking, pk=pk)
    booking.check_in_actual = timezone.now()
    booking.status = Booking.STATUS_CHECKEDIN
    booking.save()
    return redirect('bookings_list')

@login_required
def checkout(request, pk):
    booking = get_object_or_404(Booking, pk=pk)
    booking.check_out_actual = timezone.now()
    booking.status = Booking.STATUS_CHECKEDOUT
    booking.save()
    return redirect('bookings_list')

@login_required
def delete_booking(request, pk):
    booking = get_object_or_404(Booking, pk=pk)
    booking.delete()
    return redirect('bookings_list')
