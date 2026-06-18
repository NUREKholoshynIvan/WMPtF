from django.urls import path
from . import views

urlpatterns = [
    path("", views.index, name="index"),
    path("exit/<int:pk>/", views.exit_visitor, name="exit_visitor"),
]
