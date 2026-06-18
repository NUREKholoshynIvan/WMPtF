from django.urls import path
from . import views

urlpatterns = [
    path('', views.bookings_list, name='bookings_list'),
    path('checkin/<int:pk>/', views.checkin, name='checkin'),
    path('checkout/<int:pk>/', views.checkout, name='checkout'),
    path('delete/<int:pk>/', views.delete_booking, name='delete_booking'),
]
