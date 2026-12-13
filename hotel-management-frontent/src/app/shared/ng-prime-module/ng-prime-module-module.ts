import { NgModule } from '@angular/core';

import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { InputTextModule } from 'primeng/inputtext';
import { PasswordModule } from 'primeng/password';
import { CheckboxModule } from 'primeng/checkbox';
import { DividerModule } from 'primeng/divider';
import { ToastModule } from 'primeng/toast';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { TableModule } from 'primeng/table';
import { DialogModule } from 'primeng/dialog';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { SelectModule } from 'primeng/select';
import { DatePickerModule } from 'primeng/datepicker';
import { MenuModule } from 'primeng/menu';
import { ToolbarModule } from 'primeng/toolbar';
import { TagModule } from 'primeng/tag';
import { AvatarModule } from 'primeng/avatar';

@NgModule({
  imports: [
    ButtonModule,
    CardModule,
    InputTextModule,
    PasswordModule,
    CheckboxModule,
    DividerModule,
    ToastModule,
    ProgressSpinnerModule,
    TableModule,
    DialogModule,
    ConfirmDialogModule,
    SelectModule,
    DatePickerModule,
    MenuModule,
    ToolbarModule,
    TagModule,
    AvatarModule
  ],
  exports: [
    ButtonModule,
    CardModule,
    InputTextModule,
    PasswordModule,
    CheckboxModule,
    DividerModule,
    ToastModule,
    ProgressSpinnerModule,
    TableModule,
    DialogModule,
    ConfirmDialogModule,
    SelectModule,
    DatePickerModule,
    MenuModule,
    ToolbarModule,
    TagModule,
    AvatarModule
  ]
})
export class NgPrimeModule {}