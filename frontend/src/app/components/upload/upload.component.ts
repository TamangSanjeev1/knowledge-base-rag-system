import { Component, ElementRef, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from '../../services/api.service';

@Component({
  selector: 'app-upload',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './upload.component.html',
  styleUrls: ['./upload.component.css']
})
export class UploadComponent {
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;

  uploading = false;
  lastStatus: 'success' | 'error' | null = null;
  lastFilename = '';
  dragOver = false;

  readonly acceptedTypes = '.pdf,.docx,.xlsx,.txt';

  constructor(private api: ApiService) {}

  openPicker() {
    this.fileInput.nativeElement.click();
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files?.length) {
      this.upload(input.files[0]);
      input.value = '';
    }
  }

  onDrop(event: DragEvent) {
    event.preventDefault();
    this.dragOver = false;
    const file = event.dataTransfer?.files[0];
    if (file) this.upload(file);
  }

  onDragOver(event: DragEvent) {
    event.preventDefault();
    this.dragOver = true;
  }

  onDragLeave() {
    this.dragOver = false;
  }

  private upload(file: File) {
    this.uploading = true;
    this.lastStatus = null;
    this.lastFilename = file.name;

    this.api.uploadDocument(file).subscribe({
      next: () => {
        this.uploading = false;
        this.lastStatus = 'success';
        setTimeout(() => this.lastStatus = null, 4000);
      },
      error: () => {
        this.uploading = false;
        this.lastStatus = 'error';
        setTimeout(() => this.lastStatus = null, 4000);
      }
    });
  }
}
