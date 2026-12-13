import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { NgPrimeModule } from '../ng-prime-module/ng-prime-module-module';
import { MaterialModule } from '../material-module/material-module-module';


@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    NgPrimeModule,
    MaterialModule
  ],
  exports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    NgPrimeModule,
    MaterialModule
  ]
})
export class SharedModule {}