import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { RevealDirective } from '../../shared/reveal.directive';

@Component({
  selector: 'app-not-found',
  imports: [RouterLink, RevealDirective],
  template: `
    <section class="not-found" appReveal>
      <div class="not-found-copy">
        <span class="code">404 / OFF THE RECORD</span>
        <h1>This page<br /><em>isn't here.</em></h1>
        <p>
          The address may have moved, or the page was never part of the record.
          The pipeline is still where you left it.
        </p>
        <a class="btn btn-primary" routerLink="/dashboard">
          Back to dashboard
          <svg viewBox="0 0 16 16" aria-hidden="true">
            <path d="M3 13 13 3M6 3h7v7" />
          </svg>
        </a>
      </div>

      <figure class="not-found-photo">
        <img class="photo" src="/images/interior.jpg" alt="Curved modern building opening to the sky" />
        <figcaption>
          <span>LM / ARCHIVE</span>
          <strong>Every story<br />has an address.</strong>
        </figcaption>
      </figure>
    </section>
  `,
  styles: `
    .not-found {
      display: grid;
      grid-template-columns: minmax(0, 1fr) minmax(340px, 0.82fr);
      min-height: 560px;
      overflow: hidden;
      border: 1px solid rgba(255, 255, 255, 0.08);
      border-radius: var(--radius-lg);
      background: rgba(255, 255, 255, 0.04);
      backdrop-filter: blur(24px) saturate(180%);
      -webkit-backdrop-filter: blur(24px) saturate(180%);
    }

    .not-found-copy {
      display: flex;
      flex-direction: column;
      align-items: flex-start;
      justify-content: center;
      padding: clamp(34px, 6vw, 78px);
    }

    .code {
      color: var(--accent);
      font-family: var(--font-mono);
      font-size: 8px;
      letter-spacing: 0.12em;
      text-transform: uppercase;
    }

    h1 {
      margin: 20px 0 22px;
      font-size: clamp(58px, 6.5vw, 92px);
      letter-spacing: -0.05em;
      line-height: 0.84;
    }

    h1 em {
      color: #818cf8;
      font-weight: 400;
    }

    p {
      max-width: 380px;
      margin: 0 0 28px;
      color: var(--text-muted);
      font-size: 12px;
      line-height: 1.7;
    }

    .btn svg {
      width: 13px;
      height: 13px;
      fill: none;
      stroke: currentColor;
      stroke-linecap: round;
      stroke-linejoin: round;
      stroke-width: 1.4;
    }

    .not-found-photo {
      position: relative;
      min-height: 420px;
      margin: 0;
      overflow: hidden;
      background: rgba(0, 0, 0, 0.2);
    }

    .not-found-photo img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      filter: saturate(0.88) contrast(1.04) brightness(1.03);
      transition: transform 0.3s linear;
    }

    .not-found-photo::after {
      position: absolute;
      inset: 0;
      background:
        linear-gradient(0deg, rgba(3, 7, 18, 0.84), transparent 64%),
        linear-gradient(90deg, rgba(99, 102, 241, 0.12), transparent 50%);
      content: '';
    }

    .not-found-photo figcaption {
      position: absolute;
      right: 28px;
      bottom: 28px;
      left: 28px;
      z-index: 1;
      color: #f8fafc;
    }

    .not-found-photo figcaption span {
      display: block;
      margin-bottom: 8px;
      color: rgba(248, 250, 252, 0.65);
      font-family: var(--font-mono);
      font-size: 7px;
      letter-spacing: 0.1em;
    }

    .not-found-photo figcaption strong {
      font-family: var(--font-display);
      font-size: 27px;
      font-weight: 400;
      line-height: 1.02;
    }

    @media (max-width: 860px) {
      .not-found {
        grid-template-columns: 1fr;
      }

      .not-found-photo {
        min-height: 300px;
        order: -1;
      }
    }

    @media (max-width: 640px) {
      .not-found-copy {
        padding: 34px 24px 38px;
      }

      h1 {
        font-size: clamp(50px, 14vw, 66px);
      }

      .not-found-photo {
        min-height: 260px;
      }
    }
  `,
})
export class NotFound {}
