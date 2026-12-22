/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.perftests.nova.requests

import io.gatling.core.Predef._
import io.gatling.http.Predef._
import io.gatling.http.request.builder.HttpRequestBuilder

object AddYourAddressRequests extends BaseRequest {

  private val isYourAddressInTheUK                 = draftPath("is-your-address-in-uk")
  private val addressChanged                       = draftPath("address-changed")
  private val checkYourAnswersAddYourAddress       = draftPath("check-answers/your-address")
  private val addressLookupCallback                = draftPath("add-address/address-lookup-callback")
  private val addressLookupRedirectPattern: String = """^(?:https?://[^/?#\s]+)?/lookup-address/([^/?#\s]+)/begin$"""

  val navigateToIsYourAddressInTheUK: HttpRequestBuilder =
    http("Navigate to Is your address in the UK Page")
      .get(s"$baseUrl$isYourAddressInTheUK")
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(substring("Is your address in the UK?").exists)

  def selectIsYourAddressInTheUK(answer: Boolean): HttpRequestBuilder =
    http(s"Select ${if (answer) "Yes" else "No"} on Is your address in the UK Page")
      .post(s"$baseUrl$isYourAddressInTheUK")
      .formParam("csrfToken", csrfTokenExpr)
      .formParam("value", answer.toString)
      .disableFollowRedirect
      .check(status.is(303))
      .check(headerRegex("Location", addressLookupRedirectPattern).saveAs("addressLookupJourneyId"))

  def submitYourAddress(isUK: Boolean): HttpRequestBuilder =
    AddressLookupRequests.submitReviewAndConfirmYourAddress(callbackPath = addressLookupCallback, isUK = isUK)

  val navigateToAddressLookupCallback: HttpRequestBuilder =
    http("Navigate to Add your address Lookup Callback")
      .get(s"$baseUrl$addressLookupCallback")
      .queryParam("id", "#{addressLookupJourneyId}")
      .disableFollowRedirect
      .check(status.is(303))
      .check(header("Location").is(taskListPath))
}
