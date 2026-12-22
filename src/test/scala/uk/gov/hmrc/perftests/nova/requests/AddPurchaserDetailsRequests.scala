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

object AddPurchaserDetailsRequests extends BaseRequest {
  private val purchaserName                    = draftPath("purchaser-name")
  private val purchaserBusinessName            = draftPath("purchaser-business-name")
  private val checkYourAnswersPurchaserDetails = draftPath("check-answers/purchaser-details")

  val navigateToPurchaserName: HttpRequestBuilder =
    http("Navigate to Add purchaser details - Name")
      .get(s"$baseUrl$purchaserName")
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(substring("What is the purchaser’s name?").exists)

  val navigateToPurchaserBusinessName: HttpRequestBuilder =
    http("Navigate to Add purchaser details - Business Name")
      .get(s"$baseUrl$purchaserBusinessName")
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(substring("What is the purchaser’s business name?").exists)

  val submitPurchaserName: HttpRequestBuilder =
    http("Provide purchaser name and Continue")
      .post(s"$baseUrl$purchaserName")
      .formParam("csrfToken", csrfTokenExpr)
      .formParam("title", "#{purchaserTitle}")
      .formParam("firstName", "#{purchaserFirstName}")
      .formParam("lastName", "#{purchaserLastName}")
      .check(status.is(303))
      .check(header("Location").is(checkYourAnswersPurchaserDetails))

  val submitPurchaserBusinessName: HttpRequestBuilder =
    http("Provide purchaser business name and Continue")
      .post(s"$baseUrl$purchaserBusinessName")
      .formParam("csrfToken", csrfTokenExpr)
      .formParam("value", "#{purchaserBusinessName}")
      .check(status.is(303))
      .check(header("Location").is(checkYourAnswersPurchaserDetails))

  val navigateToCheckYourAnswersPurchaserDetails: HttpRequestBuilder =
    http("Navigate to Check your answers - Add purchaser details Page")
      .get(s"$baseUrl$checkYourAnswersPurchaserDetails")
      .check(status.is(200))
      .check(saveCsrfToken())
      .check(substring("Add purchaser details").exists)
      .check(substring("Check your answers").exists)

  val submitCheckYourAnswersPurchaserDetails: HttpRequestBuilder =
    http("Submit Check your answers - Add purchaser details Page")
      .post(s"$baseUrl$checkYourAnswersPurchaserDetails")
      .formParam("csrfToken", csrfTokenExpr)
      .check(status.is(303))
      .check(header("Location").is(taskListPath))
}
