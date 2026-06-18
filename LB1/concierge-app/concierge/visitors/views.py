from django.shortcuts import render, get_object_or_404, redirect
from django.contrib.auth.decorators import login_required
from django.utils import timezone
from .models import Visitor
from .forms import EnterForm

@login_required
def index(request):
    inside = Visitor.objects.filter(exited_at__isnull=True)
    exited = Visitor.objects.filter(exited_at__isnull=False)
    form = EnterForm()

    if request.method == 'POST':
        form = EnterForm(request.POST)
        if form.is_valid():
            form.save()
            return redirect('index')

    return render(request, 'visitors/index.html', {
        'form': form,
        'inside': inside,
        'exited': exited,
    })

@login_required
def exit_visitor(request, pk):
    visitor = get_object_or_404(Visitor, pk=pk)
    visitor.exited_at = timezone.now()
    visitor.save()
    return redirect('index')
